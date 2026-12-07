package com.geekyhacker.virtualthreads;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Toy runner: random page reads from many virtual threads. Not a real benchmark
 * (no warm-up control, no O_DIRECT, no JMH).
 */
public final class ReadBenchmark {

    private ReadBenchmark() {
    }

    public static double run(PageReader reader, long fileSize, int pageSize,
                             int virtualThreads, int readsPerThread) {
        long pages = Math.max(1, fileSize / pageSize);
        long start = System.nanoTime();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int t = 0; t < virtualThreads; t++) {
                executor.submit(() -> {
                    for (int i = 0; i < readsPerThread; i++) {
                        long page = ThreadLocalRandom.current().nextLong(pages);
                        try {
                            reader.read(page * pageSize, pageSize);
                        } catch (IOException e) {
                            throw new UncheckedIOException(e);
                        }
                    }
                });
            }
        }
        double seconds = (System.nanoTime() - start) / 1_000_000_000.0;
        return (double) virtualThreads * readsPerThread / seconds;
    }

    public static void main(String[] args) throws IOException {
        Path file = Path.of(args[0]);
        long size = Files.size(file);
        try (PageReader direct = new ChannelPageReader(file);
             PageReader handoff = new HandoffPageReader(new ChannelPageReader(file), 4)) {
            System.out.printf("FileChannel: %.0f reads/s%n", run(direct, size, 4096, 256, 1000));
            System.out.printf("Hand-off:    %.0f reads/s%n", run(handoff, size, 4096, 256, 1000));
        }
    }
}
