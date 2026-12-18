package com.geekyhacker.micronaut;

import io.micronaut.retry.annotation.Retryable;
import jakarta.inject.Singleton;

import java.util.concurrent.atomic.AtomicInteger;

@Singleton
public class BookService {

    private final AtomicInteger calls = new AtomicInteger();
    private final AtomicInteger onceCalls = new AtomicInteger();
    private final AtomicInteger unknownCalls = new AtomicInteger();

    @Retryable(name = "books")
    public String fetchTitle() {
        if (calls.incrementAndGet() < 3) {
            throw new IllegalStateException("Upstream not ready");
        }
        return "Effective Java";
    }

    @Retryable(name = "books", attempts = "1")
    public String fetchTitleOnce() {
        onceCalls.incrementAndGet();
        throw new IllegalStateException("Always fails");
    }

    @Retryable(name = "does-not-exist")
    public String fetchWithUnknownPolicy() {
        unknownCalls.incrementAndGet();
        return "never reached";
    }

    public int calls() {
        return calls.get();
    }

    public int onceCalls() {
        return onceCalls.get();
    }

    public int unknownCalls() {
        return unknownCalls.get();
    }
}
