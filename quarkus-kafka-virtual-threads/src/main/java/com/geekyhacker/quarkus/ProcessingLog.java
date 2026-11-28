package com.geekyhacker.quarkus;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

@ApplicationScoped
public class ProcessingLog {

    public record Entry(String orderId, boolean virtual, String thread) {
    }

    private final Queue<Entry> entries = new ConcurrentLinkedQueue<>();
    private final AtomicInteger inFlight = new AtomicInteger();
    private final AtomicInteger maxInFlight = new AtomicInteger();

    public void started() {
        int current = inFlight.incrementAndGet();
        maxInFlight.accumulateAndGet(current, Math::max);
    }

    public void finished() {
        inFlight.decrementAndGet();
    }

    public void record(String orderId, boolean virtual, String thread) {
        entries.add(new Entry(orderId, virtual, thread));
    }

    public List<Entry> entries() {
        return List.copyOf(entries);
    }

    public int maxInFlight() {
        return maxInFlight.get();
    }

    public void clear() {
        entries.clear();
        maxInFlight.set(0);
    }
}
