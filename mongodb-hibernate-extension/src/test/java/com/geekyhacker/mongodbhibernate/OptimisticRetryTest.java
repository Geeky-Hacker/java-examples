package com.geekyhacker.mongodbhibernate;

import jakarta.persistence.OptimisticLockException;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OptimisticRetryTest {

    @Test
    void retriesUntilTheActionSucceeds() {
        AtomicInteger calls = new AtomicInteger();

        String result = OptimisticRetry.run(3, () -> {
            if (calls.incrementAndGet() < 3) {
                throw new OptimisticLockException("conflict");
            }
            return "done";
        });

        assertEquals("done", result);
        assertEquals(3, calls.get());
    }

    @Test
    void givesUpAfterMaxAttempts() {
        AtomicInteger calls = new AtomicInteger();

        assertThrows(OptimisticLockException.class, () -> OptimisticRetry.run(2, () -> {
            calls.incrementAndGet();
            throw new OptimisticLockException("conflict");
        }));

        assertEquals(2, calls.get());
    }

    @Test
    void doesNotRetryOtherExceptions() {
        AtomicInteger calls = new AtomicInteger();

        assertThrows(IllegalStateException.class, () -> OptimisticRetry.run(5, () -> {
            calls.incrementAndGet();
            throw new IllegalStateException("boom");
        }));

        assertEquals(1, calls.get());
    }

    @Test
    void rejectsInvalidAttemptCount() {
        assertThrows(IllegalArgumentException.class, () -> OptimisticRetry.run(0, () -> "x"));
    }
}
