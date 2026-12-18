package org.example.docs.service;

import org.example.docs.model.ResignationRequest;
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
public class ResignationService {

    private static final Logger log = LoggerFactory.getLogger(ResignationService.class);

    private final ObjectMapper objectMapper;

    public ResignationService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public byte[] render(ResignationRequest request) {
        Map<String, String> data = Map.of(
                "organizationName", request.organizationName(),
                "employeeFullName", request.employeeFullName(),
                "position", request.position(),
                "resignationDate", request.resignationDate().toString(),
                "applicationDate", request.applicationDate().toString(),
                "directorName", request.directorName()
        );

        Path dir = null;
        try {
            dir = Files.createTempDirectory("resignation-");

            try (InputStream template = new ClassPathResource("templates/resignation/template.typ").getInputStream()) {
                Files.copy(template, dir.resolve("template.typ"));
            }
            Files.writeString(
                    dir.resolve("data.json"),
                    objectMapper.writeValueAsString(data),
                    StandardCharsets.UTF_8
            );

            Process process = new ProcessBuilder("typst", "compile", "template.typ", "resignation.pdf")
                    .directory(dir.toFile())
                    .redirectErrorStream(true)
                    .start();

            if (!process.waitFor(60, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Typst не успел собрать PDF");
            }

            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (process.exitValue() != 0) {
                log.error("Typst compilation failed: {}", output);
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Typst завершился с ошибкой");
            }

            return Files.readAllBytes(dir.resolve("resignation.pdf"));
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
}
