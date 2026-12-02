package com.geekyhacker.ffmpeg;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * A started process whose stdout and stderr are consumed line by line on
 * virtual threads, with graceful cancellation.
 */
public final class RunningProcess {

    private final Process process;
    private final Thread stdoutPump;
    private final Thread stderrPump;

    private RunningProcess(Process process, Thread stdoutPump, Thread stderrPump) {
        this.process = process;
        this.stdoutPump = stdoutPump;
        this.stderrPump = stderrPump;
    }

    public static RunningProcess start(List<String> command,
                                       Consumer<String> onStdoutLine,
                                       Consumer<String> onStderrLine) throws IOException {
        Process process = new ProcessBuilder(command).start();
        Thread out = Thread.ofVirtual().start(() -> pump(process.getInputStream(), onStdoutLine));
        Thread err = Thread.ofVirtual().start(() -> pump(process.getErrorStream(), onStderrLine));
        return new RunningProcess(process, out, err);
    }

    private static void pump(InputStream stream, Consumer<String> consumer) {
        try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                consumer.accept(line);
            }
        } catch (IOException ignored) {
            // the stream is closed when the process dies
        }
    }

    public boolean isAlive() {
        return process.isAlive();
    }

    /** Waits for the process to exit and for all output to be consumed. */
    public int await() throws InterruptedException {
        int exit = process.waitFor();
        stdoutPump.join();
        stderrPump.join();
        return exit;
    }

    /**
     * Asks the process to stop so FFmpeg can finalize its output file. Falls back to a
     * forced kill when the process does not exit within the grace period.
     */
    public int cancel(Duration grace) throws InterruptedException {
        if (process.isAlive()) {
            if (process.supportsNormalTermination()) {
                process.destroy();
            } else {
                sendQuit();
            }
            if (!process.waitFor(grace.toMillis(), TimeUnit.MILLISECONDS)) {
                process.destroyForcibly();
                process.waitFor();
            }
        }
        return await();
    }

    private void sendQuit() {
        try {
            var stdin = process.getOutputStream();
            stdin.write('q');
            stdin.flush();
        } catch (IOException ignored) {
            // already gone
        }
    }
}
