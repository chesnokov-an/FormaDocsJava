package org.example.docs.service;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Service
public class DocumentJobService {

    private static final Logger log = LoggerFactory.getLogger(DocumentJobService.class);

    private final Map<UUID, Job> jobs = new ConcurrentHashMap<>();
    private final ThreadPoolExecutor executor;
    private final JobFileStorage storage;
    private final Duration ttl;

    public DocumentJobService(@Value("${documents.jobs.workers:2}") int workers,
                              @Value("${documents.jobs.queue-capacity:20}") int queueCapacity,
                              @Value("${documents.jobs.ttl:1h}") Duration ttl,
                              JobFileStorage storage) {
        this.ttl = ttl;
        this.storage = storage;
        this.executor = new ThreadPoolExecutor(
                workers, workers, 0, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(queueCapacity),
                Thread.ofPlatform().daemon().name("doc-job-", 0).factory()
        );
    }

    public Job submit(PdfRenderer renderer, String filename) {
        cleanup();

        Job job = new Job(UUID.randomUUID(), filename);
        jobs.put(job.id, job);

        try {
            executor.execute(() -> run(job, renderer));
        } catch (RejectedExecutionException e) {
            jobs.remove(job.id);
            throw new QueueFullException();
        }

        return job;
    }

    public byte[] renderAndWait(PdfRenderer renderer, String filename) {
        Job job;
        try {
            job = submit(renderer, filename);
        } catch (QueueFullException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Сервис перегружен. Попробуйте позже."
            );
        }

        try {
            job.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Сборка PDF прервана",
                    e
            );
        }

        try {
            if (job.isFailed()) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Не удалось собрать документ"
                );
            }
            return read(job);
        } finally {
            jobs.remove(job.id);
            storage.delete(job.file);
        }
    }

    public Job find(UUID id) {
        return jobs.get(id);
    }

    public byte[] read(Job job) {
        try {
            return storage.read(job.file);
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Не удалось прочитать PDF", e);
        }
    }

    private void run(Job job, PdfRenderer renderer) {
        job.state = State.RUNNING;
        Path file = storage.pathFor(job.id);
        try {
            renderer.render(file);
            job.file = file;
            job.state = State.DONE;
        } catch (Exception e) {
            log.error("Document job {} failed", job.id, e);
            storage.delete(file);
            job.error = "Не удалось собрать документ";
            job.state = State.FAILED;
        } finally {
            job.finish();
        }
    }

    private void cleanup() {
        Instant cutoff = Instant.now().minus(ttl);
        jobs.entrySet().removeIf(entry -> {
            Job job = entry.getValue();
            if (job.isInProgress() || !job.createdAt.isBefore(cutoff)) {
                return false;
            }
            storage.delete(job.file);
            return true;
        });
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdownNow();
        jobs.values().forEach(job -> storage.delete(job.file));
        storage.deleteDirectory();
    }

    public static class QueueFullException extends RuntimeException {
    }

    public enum State {
        QUEUED, RUNNING, DONE, FAILED
    }

    public static final class Job {

        private final UUID id;
        private final String filename;
        private final Instant createdAt = Instant.now();
        private final CountDownLatch done = new CountDownLatch(1);

        private volatile State state = State.QUEUED;
        private volatile Path file;
        private volatile String error;

        private Job(UUID id, String filename) {
            this.id = id;
            this.filename = filename;
        }

        private void await() throws InterruptedException {
            done.await();
        }

        private void finish() {
            done.countDown();
        }

        public UUID getId() { return id; }

        public String getFilename() { return filename; }

        public String getError() { return error; }

        public boolean isInProgress() { return state == State.QUEUED || state == State.RUNNING; }

        public boolean isDone() { return state == State.DONE; }

        public boolean isFailed() { return state == State.FAILED; }
    }
}
