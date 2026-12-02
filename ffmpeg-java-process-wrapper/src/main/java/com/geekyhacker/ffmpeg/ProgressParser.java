package com.geekyhacker.ffmpeg;

import java.util.Optional;

/**
 * Parses the key=value output of {@code ffmpeg -progress pipe:1}. Each block ends
 * with a {@code progress=continue} or {@code progress=end} line.
 */
public final class ProgressParser {

    public record Progress(long outTimeUs, long frame, boolean finished) {

        public double fraction(double durationSeconds) {
            if (durationSeconds <= 0) {
                return 0;
            }
            return Math.min(1.0, outTimeUs / (durationSeconds * 1_000_000));
        }
    }

    private long outTimeUs;
    private long frame;

    public Optional<Progress> accept(String line) {
        int eq = line.indexOf('=');
        if (eq < 0) {
            return Optional.empty();
        }
        String key = line.substring(0, eq);
        String value = line.substring(eq + 1).trim();
        switch (key) {
            case "out_time_us" -> outTimeUs = parseLong(value, outTimeUs);
            case "frame" -> frame = parseLong(value, frame);
            case "progress" -> {
                return Optional.of(new Progress(outTimeUs, frame, value.equals("end")));
            }
            default -> {
            }
        }
        return Optional.empty();
    }

    private static long parseLong(String value, long previous) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            // "N/A" at the start and near the end: keep the last valid value
            return previous;
        }
    }
}
