package com.geekyhacker.virtualthreads;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.LinkedBlockingQueue;

public final class PollerBackend implements ReadBackend {

    private record Request(long position, ByteBuffer dst, CompletableFuture<Integer> result) {}

    private final FileChannel channel;
    private final BlockingQueue<Request> queue = new LinkedBlockingQueue<>();
    private final Thread poller;

    public PollerBackend(Path file) throws IOException {
        this.channel = FileChannel.open(file, StandardOpenOption.READ);
        this.poller = Thread.ofPlatform().name("file-poller").daemon().start(this::pollLoop);
    }

    @Override
    public int read(long position, ByteBuffer dst) throws IOException {
        Request request = new Request(position, dst, new CompletableFuture<>());
        queue.add(request);
        try {
            return request.result().get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while waiting for read", e);
        } catch (ExecutionException e) {
            throw new IOException(e.getCause());
        }
    }

    private void pollLoop() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Request request = queue.take();
                try {
                    request.result().complete(channel.read(request.dst(), request.position()));
                } catch (IOException e) {
                    request.result().completeExceptionally(e);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void close() throws IOException {
        poller.interrupt();
        channel.close();
    }
}
