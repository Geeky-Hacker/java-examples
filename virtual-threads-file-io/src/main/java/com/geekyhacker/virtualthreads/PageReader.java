package com.geekyhacker.virtualthreads;

import java.io.Closeable;
import java.io.IOException;

public interface PageReader extends Closeable {

    byte[] read(long offset, int length) throws IOException;
}
