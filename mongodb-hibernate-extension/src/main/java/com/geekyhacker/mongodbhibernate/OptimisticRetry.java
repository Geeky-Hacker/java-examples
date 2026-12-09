package com.geekyhacker.mongodbhibernate;

import jakarta.persistence.OptimisticLockException;

import java.util.function.Supplier;

/**
 * Re-runs an action when it fails with an optimistic lock conflict.
 * The action must load fresh state on every call.
 */
public final class OptimisticRetry {

    private OptimisticRetry() {
    }

    public static <T> T run(int maxAttempts, Supplier<T> action) {
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("maxAttempts must be at least 1");
        }
        OptimisticLockException last = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return action.get();
            } catch (OptimisticLockException e) {
                last = e;
            }
        }
        throw last;
    }
}
