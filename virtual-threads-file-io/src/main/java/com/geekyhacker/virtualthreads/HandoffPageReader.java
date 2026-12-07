package com.geekyhacker.virtualthreads;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Hands the blocking read to a bounded pool of platform threads. The calling
 * virtual thread only waits on a Future, so it parks and frees its carrier.
 */
public class HandoffPageReader implements PageReader {

    private final PageReader delegate;
    private final ExecutorService ioPool;

    public HandoffPageReader(PageReader delegate, int ioThreads) {
        this.delegate = delegate;
        this.ioPool = Executors.newFixedThreadPool(ioThreads);
    }

    @Override
    public byte[] read(long offset, int length) throws IOException {
        Future<byte[]> future = ioPool.submit(() -> delegate.read(offset, length));
        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new InterruptedIOException("Interrupted while waiting for read");
        } catch (ExecutionException e) {
            throw new IOException(e.getCause());
        }
    }

    @Override
    public void close() throws IOException {
        ioPool.shutdown();
        delegate.close();
    }
}
