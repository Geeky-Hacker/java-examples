package com.geekyhacker.virtualthreads;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;

public final class ReadLoad {

    private ReadLoad() {}

    public static long run(ReadBackend backend, int tasks, int blockSize, long fileSize)
            throws Exception {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Integer>> futures = new ArrayList<>();
            for (int i = 0; i < tasks; i++) {
                long position = ThreadLocalRandom.current().nextLong(fileSize - blockSize);
                futures.add(executor.submit(() ->
                        backend.read(position, ByteBuffer.allocate(blockSize))));
            }
            long total = 0;
            for (Future<Integer> future : futures) {
                total += future.get();
            }
            return total;
        }
    }

    public static Path createFile(long size) throws IOException {
        Path file = Files.createTempFile("reads", ".bin");
        file.toFile().deleteOnExit();
        byte[] chunk = new byte[1 << 20];
        for (int i = 0; i < chunk.length; i++) {
            chunk[i] = (byte) (i * 31);
        }
        try (var out = Files.newOutputStream(file)) {
            for (long written = 0; written < size; written += chunk.length) {
                out.write(chunk);
            }
        }
        return file;
    }

    public static void main(String[] args) throws Exception {
        long size = 64L << 20;
        Path file = createFile(size);
        int tasks = 100_000;
        try (ReadBackend blocking = new BlockingBackend(file);
             ReadBackend poller = new PollerBackend(file)) {
            for (ReadBackend backend : List.of(blocking, poller)) {
                long start = System.nanoTime();
                run(backend, tasks, 4096, size);
                double seconds = (System.nanoTime() - start) / 1e9;
                System.out.printf("%s: %.0f reads/s%n",
                        backend.getClass().getSimpleName(), tasks / seconds);
            }
        }
    }
}
