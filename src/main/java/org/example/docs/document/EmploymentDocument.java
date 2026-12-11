package org.example.docs.document;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/documents/employment")
public class EmploymentDocument {

    private static final Logger log = LoggerFactory.getLogger(EmploymentDocument.class);

    private final ObjectMapper objectMapper;

    public EmploymentDocument(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostMapping(produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> create(@Valid @RequestBody Request request) {
        byte[] pdf = render(request);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"employment.pdf\"")
                .body(pdf);
    }

    private byte[] render(Request request) {
        Map<String, String> data = Map.of(
                "organizationName", request.organizationName(),
                "employeeFullName", request.employeeFullName(),
                "position", request.position(),
                "employmentDate", request.employmentDate().toString(),
                "salary", formatMoney(request.salary()),
                "issueDate", request.issueDate().toString(),
                "directorName", request.directorName()
        );

        Path dir = null;
        try {
            dir = Files.createTempDirectory("employment-");

            try (InputStream template = new ClassPathResource("templates/employment/template.typ").getInputStream()) {
                Files.copy(template, dir.resolve("template.typ"));
            }
            Files.writeString(
                    dir.resolve("data.json"),
                    objectMapper.writeValueAsString(data),
                    StandardCharsets.UTF_8
            );

            Process process = new ProcessBuilder("typst", "compile", "template.typ", "employment.pdf")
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

            return Files.readAllBytes(dir.resolve("employment.pdf"));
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

    private static String formatMoney(BigDecimal value) {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.forLanguageTag("ru"));
        DecimalFormat format = new DecimalFormat("#,##0.00", symbols);
        return format.format(value).replace('\u00A0', ' ');
    }

    public record Request(

            @NotBlank
            @Size(max = 200)
            String organizationName,

            @NotBlank
            @Size(max = 120)
            String employeeFullName,

            @NotBlank
            @Size(max = 120)
            String position,

            @NotNull
            @PastOrPresent
            LocalDate employmentDate,

            @NotNull
            @DecimalMin("0.00")
            @Digits(integer = 10, fraction = 2)
            BigDecimal salary,

            @NotNull
            @PastOrPresent
            LocalDate issueDate,

            @NotBlank
            @Size(max = 200)
            String directorName
    ) {

        @AssertTrue(message = "Дата выдачи не может быть раньше даты приёма")
        public boolean isIssueDateValid() {
            return issueDate == null
                    || employmentDate == null
                    || !issueDate.isBefore(employmentDate);
        }
    }
}
