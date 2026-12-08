package com.geekyhacker.virtualthreads;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.ByteBuffer;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class ReadBackendTest {

    private static final long FILE_SIZE = 4L << 20;

    @Test
    void bothBackendsReturnTheSameBytes() throws Exception {
        Path file = ReadLoad.createFile(FILE_SIZE);
        try (ReadBackend blocking = new BlockingBackend(file);
             ReadBackend poller = new PollerBackend(file)) {
            ByteBuffer a = ByteBuffer.allocate(512);
            ByteBuffer b = ByteBuffer.allocate(512);

            assertEquals(512, blocking.read(1000, a));
            assertEquals(512, poller.read(1000, b));

            assertArrayEquals(a.array(), b.array());
            assertEquals((byte) (1000 * 31), a.get(0));
        }
    }

    @Test
    void manyVirtualThreadsAllComplete() throws Exception {
        Path file = ReadLoad.createFile(FILE_SIZE);
        try (ReadBackend poller = new PollerBackend(file)) {
            long total = ReadLoad.run(poller, 1000, 4096, FILE_SIZE);

            assertEquals(1000L * 4096, total);
        }
    }
}
