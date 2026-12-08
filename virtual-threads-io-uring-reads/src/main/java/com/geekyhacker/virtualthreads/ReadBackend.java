package com.geekyhacker.virtualthreads;

import java.io.IOException;
import java.nio.ByteBuffer;

public interface ReadBackend extends AutoCloseable {

    int read(long position, ByteBuffer dst) throws IOException;

    @Override
    void close() throws IOException;
}
