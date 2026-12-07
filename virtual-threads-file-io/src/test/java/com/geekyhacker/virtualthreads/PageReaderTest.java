package com.geekyhacker.virtualthreads;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PageReaderTest {

    private static final int PAGE = 4096;

    @TempDir
    Path tempDir;

    private byte[] createFile(Path file, int size) throws IOException {
        byte[] data = new byte[size];
        new Random(42).nextBytes(data);
        Files.write(file, data);
        return data;
    }

    @Test
    void bothReadersReturnTheFileContentOnVirtualThreads() throws Exception {
        Path file = tempDir.resolve("data.bin");
        byte[] data = createFile(file, 64 * PAGE);
        AtomicInteger mismatches = new AtomicInteger();

        try (PageReader direct = new ChannelPageReader(file);
             PageReader handoff = new HandoffPageReader(new ChannelPageReader(file), 2);
             var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (PageReader reader : new PageReader[]{direct, handoff}) {
                for (int page = 0; page < 64; page++) {
                    int p = page;
                    executor.submit(() -> {
                        byte[] expected = Arrays.copyOfRange(data, p * PAGE, (p + 1) * PAGE);
                        try {
                            if (!Arrays.equals(expected, reader.read((long) p * PAGE, PAGE))) {
                                mismatches.incrementAndGet();
                            }
                        } catch (IOException e) {
                            mismatches.incrementAndGet();
                        }
                    });
                }
            }
            executor.shutdown();
            assertTrue(executor.awaitTermination(30, TimeUnit.SECONDS));
        }
        assertEquals(0, mismatches.get());
    }

    @Test
    void shortReadAtEndOfFileReturnsRemainingBytes() throws Exception {
        Path file = tempDir.resolve("short.bin");
        byte[] data = createFile(file, PAGE + 100);

        try (PageReader reader = new HandoffPageReader(new ChannelPageReader(file), 1)) {
            assertArrayEquals(Arrays.copyOfRange(data, PAGE, PAGE + 100), reader.read(PAGE, PAGE));
        }
    }

    @Test
    void waitingOnFutureReleasesTheCarrier() throws Exception {
        // Surefire runs with a single carrier thread (see pom.xml). All virtual
        // threads can only start if waiting on a future unmounts them.
        int threads = 50;
        CompletableFuture<Void> gate = new CompletableFuture<>();
        CountDownLatch started = new CountDownLatch(threads);

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < threads; i++) {
                executor.submit(() -> {
                    started.countDown();
                    return gate.join();
                });
            }
            assertTrue(started.await(10, TimeUnit.SECONDS));
            gate.complete(null);
        }
    }
}
