package com.geekyhacker.ffmpeg;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Runs a command to completion and captures stdout and stderr without risking
 * the pipe-buffer deadlock: both streams are drained on virtual threads while
 * the calling thread waits.
 */
public final class ProcessRunner {

    public record Result(int exitCode, String stdout, String stderr) {
    }

    private ProcessRunner() {
    }

    public static Result run(List<String> command, Duration timeout)
            throws IOException, InterruptedException {
        Process process = new ProcessBuilder(command).start();
        process.getOutputStream().close();

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<String> stdout = executor.submit(() -> readAll(process.getInputStream()));
            Future<String> stderr = executor.submit(() -> readAll(process.getErrorStream()));

            if (!process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
                process.destroyForcibly();
                throw new IOException("Process timed out after " + timeout);
            }
            return new Result(process.exitValue(), get(stdout), get(stderr));
        }
    }

    private static String readAll(InputStream in) throws IOException {
        return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }

    private static String get(Future<String> future) throws IOException, InterruptedException {
        try {
            return future.get();
        } catch (ExecutionException e) {
            throw new IOException("Failed to read process output", e.getCause());
        }
    }
}
