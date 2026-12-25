package org.example.docs.service;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocumentJobServiceTest {

    @Test
    void streamsRenderedPdfToJobFile() throws Exception {
        JobFileStorage storage = new JobFileStorage();
        DocumentJobService service = new DocumentJobService(
                1, 1, Duration.ofMinutes(1), storage
        );

        try {
            DocumentJobService.Job job = service.submit(
                    output -> write(output, "%PDF-test"),
                    "test.pdf"
            );

            for (int attempt = 0; attempt < 100 && !job.isDone() && !job.isFailed(); attempt++) {
                Thread.sleep(20);
            }

            assertTrue(job.isDone());
            assertEquals("test.pdf", job.getFilename());
            assertEquals(
                    "%PDF-test",
                    new String(service.read(job), StandardCharsets.UTF_8)
            );
        } finally {
            service.shutdown();
        }
    }

    @Test
    void renderAndWaitReturnsPdfBytes() {
        JobFileStorage storage = new JobFileStorage();
        DocumentJobService service = new DocumentJobService(
                1, 1, Duration.ofMinutes(1), storage
        );

        try {
            byte[] pdf = service.renderAndWait(
                    output -> write(output, "%PDF-test"),
                    "test.pdf"
            );

            assertEquals(
                    "%PDF-test",
                    new String(pdf, StandardCharsets.UTF_8)
            );
        } finally {
            service.shutdown();
        }
    }

    private static void write(Path output, String content) {
        try {
            Files.writeString(output, content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
