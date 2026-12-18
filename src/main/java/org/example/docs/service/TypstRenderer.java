package org.example.docs.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class TypstRenderer {

    private static final Logger log = LoggerFactory.getLogger(TypstRenderer.class);
    private static final long TIMEOUT_SECONDS = 60;

    private final ObjectMapper objectMapper;

    public TypstRenderer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public byte[] render(String template, Map<String, String> data) {
        Path output = null;
        try {
            output = Files.createTempFile("typst-", ".pdf");
            render(template, data, output);
            return Files.readAllBytes(output);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Не удалось собрать PDF", e);
        } finally {
            if (output != null) {
                try {
                    Files.deleteIfExists(output);
                } catch (IOException e) {
                    log.warn("Не удалось удалить временный PDF {}", output, e);
                }
            }
        }
    }

    public void render(String template, Map<String, String> data, Path output) {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("typst-");

            try (InputStream input = new ClassPathResource(
                    "templates/" + template + "/template.typ").getInputStream()) {
                Files.copy(input, dir.resolve("template.typ"));
            }
            Files.writeString(
                    dir.resolve("data.json"),
                    objectMapper.writeValueAsString(data),
                    StandardCharsets.UTF_8
            );

            Path logFile = dir.resolve("typst.log");
            Process process = new ProcessBuilder(
                    "typst", "compile", "template.typ", output.toAbsolutePath().toString())
                    .directory(dir.toFile())
                    .redirectErrorStream(true)
                    .redirectOutput(logFile.toFile())
                    .start();

            if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Typst не успел собрать PDF");
            }

            if (process.exitValue() != 0) {
                log.error("Typst compilation failed: {}", readLog(logFile));
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Typst завершился с ошибкой");
            }
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Не удалось собрать PDF", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Сборка PDF прервана", e);
        } finally {
            if (dir != null) {
                FileSystemUtils.deleteRecursively(dir.toFile());
            }
        }
    }

    private static String readLog(Path logFile) {
        try {
            return Files.readString(logFile, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "<не удалось прочитать вывод typst: " + e.getMessage() + ">";
        }
    }
}
