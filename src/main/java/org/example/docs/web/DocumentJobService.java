package org.example.docs.web;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Service
public class DocumentJobService {

    private static final Logger log = LoggerFactory.getLogger(DocumentJobService.class);

    private final Map<UUID, Job> jobs = new ConcurrentHashMap<>();
    private final ThreadPoolExecutor executor;
    private final Path directory;
    private final Duration ttl;

    public DocumentJobService(@Value("${documents.jobs.workers:2}") int workers,
                              @Value("${documents.jobs.queue-capacity:20}") int queueCapacity,
                              @Value("${documents.jobs.ttl:1h}") Duration ttl) {
        this.ttl = ttl;
        this.executor = new ThreadPoolExecutor(
                workers, workers, 0, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(queueCapacity),
                Thread.ofPlatform().daemon().name("doc-job-", 0).factory()
        );
        try {
            this.directory = Files.createTempDirectory("docs-jobs-");
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось создать каталог заданий", e);
        }
    }

    public Job submit(Supplier<byte[]> renderer, String filename) {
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

    public Job find(UUID id) {
        return jobs.get(id);
    }

    public byte[] read(Job job) {
        try {
            return Files.readAllBytes(job.file);
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Не удалось прочитать PDF", e);
        }
    }

    private void run(Job job, Supplier<byte[]> renderer) {
        job.state = State.RUNNING;
        try {
            byte[] pdf = renderer.get();
            Path file = directory.resolve(job.id + ".pdf");
            Files.write(file, pdf);
            job.file = file;
            job.state = State.DONE;
        } catch (Exception e) {
            log.error("Document job {} failed", job.id, e);
            job.error = "Не удалось собрать документ";
            job.state = State.FAILED;
        }
    }

    private void cleanup() {
        Instant cutoff = Instant.now().minus(ttl);
        jobs.entrySet().removeIf(entry -> {
            Job job = entry.getValue();
            if (job.isInProgress() || !job.createdAt.isBefore(cutoff)) {
                return false;
            }
            deleteFile(job);
            return true;
        });
    }

    private void deleteFile(Job job) {
        if (job.file == null) {
            return;
        }
        try {
            Files.deleteIfExists(job.file);
        } catch (IOException e) {
            log.warn("Не удалось удалить файл задания {}", job.id, e);
        }
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdownNow();
        jobs.values().forEach(this::deleteFile);
        try {
            Files.deleteIfExists(directory);
        } catch (IOException ignored) {
        }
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

        private volatile State state = State.QUEUED;
        private volatile Path file;
        private volatile String error;

        private Job(UUID id, String filename) {
            this.id = id;
            this.filename = filename;
        }

        public UUID getId() { return id; }

        public String getFilename() { return filename; }

        public String getError() { return error; }

        public boolean isInProgress() { return state == State.QUEUED || state == State.RUNNING; }

        public boolean isDone() { return state == State.DONE; }

        public boolean isFailed() { return state == State.FAILED; }
    }
}
