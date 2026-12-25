package org.example.docs.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Slf4j
@Component
public class JobFileStorage {

    private final Path directory;

    public JobFileStorage() {
        try {
            this.directory = Files.createTempDirectory("docs-jobs-");
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось создать каталог заданий", e);
        }
    }

    public Path pathFor(UUID jobId) {
        return directory.resolve(jobId + ".pdf");
    }

    public byte[] read(Path file) throws IOException {
        return Files.readAllBytes(file);
    }

    public void delete(Path file) {
        if (file == null) {
            return;
        }
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            log.warn("Не удалось удалить файл задания {}", file, e);
        }
    }

    public void deleteDirectory() {
        try {
            Files.deleteIfExists(directory);
        } catch (IOException e) {
            log.warn("Не удалось удалить каталог заданий {}", directory, e);
        }
    }
}
