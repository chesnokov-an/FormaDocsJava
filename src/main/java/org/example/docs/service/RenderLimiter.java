package org.example.docs.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.Semaphore;
import java.util.function.Supplier;

@Service
public class RenderLimiter {

    private final Semaphore permits;

    public RenderLimiter(@Value("${documents.api.max-concurrent:2}") int maxConcurrent) {
        this.permits = new Semaphore(maxConcurrent);
    }

    public <T> T execute(Supplier<T> action) {
        if (!permits.tryAcquire()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Сервис перегружен. Попробуйте позже."
            );
        }
        try {
            return action.get();
        } finally {
            permits.release();
        }
    }
}
