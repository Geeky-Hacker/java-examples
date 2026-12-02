package com.geekyhacker.ffmpeg;

import java.util.List;
import java.util.OptionalDouble;

/** ffprobe JSON output mapped to records. Numeric strings stay strings and are converted on demand. */
public record ProbeResult(Format format, List<StreamInfo> streams) {

    public record Format(String formatName, String duration, String size, String bitRate) {

        public double durationSeconds() {
            return duration == null ? 0 : Double.parseDouble(duration);
        }
    }

    public record StreamInfo(int index, String codecType, String codecName,
                             Integer width, Integer height, String rFrameRate) {

        public OptionalDouble frameRate() {
            if (rFrameRate == null) {
                return OptionalDouble.empty();
            }
            String[] parts = rFrameRate.split("/");
            try {
                double numerator = Double.parseDouble(parts[0]);
                double denominator = parts.length > 1 ? Double.parseDouble(parts[1]) : 1;
                if (denominator == 0) {
                    return OptionalDouble.empty();
                }
                return OptionalDouble.of(numerator / denominator);
            } catch (NumberFormatException e) {
                return OptionalDouble.empty();
            }
        }
    }
}
