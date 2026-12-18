package org.example.docs.service;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RenderLimiterTest {

    @Test
    void rejectsWhenAllPermitsAreBusy() throws Exception {
        RenderLimiter limiter = new RenderLimiter(1);
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);

        Thread holder = Thread.ofPlatform().start(() -> limiter.execute(() -> {
            started.countDown();
            try {
                release.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return null;
        }));

        assertTrue(started.await(5, TimeUnit.SECONDS));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> limiter.execute(() -> "ok")
        );
        assertEquals(503, exception.getStatusCode().value());

        release.countDown();
        holder.join(5000);
    }

    @Test
    void releasesPermitAfterFailure() {
        RenderLimiter limiter = new RenderLimiter(1);

        assertThrows(IllegalStateException.class, () -> limiter.execute(() -> {
            throw new IllegalStateException("boom");
        }));

        assertEquals("ok", limiter.execute(() -> "ok"));
    }
}
