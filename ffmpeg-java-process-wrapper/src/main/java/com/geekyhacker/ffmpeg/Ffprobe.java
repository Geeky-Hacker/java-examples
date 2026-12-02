package com.geekyhacker.ffmpeg;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

public final class Ffprobe {

    private static final JsonMapper MAPPER = JsonMapper.builder()
            .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    private Ffprobe() {
    }

    public static List<String> command(String ffprobeBinary, Path input) {
        return List.of(ffprobeBinary, "-v", "error", "-print_format", "json",
                "-show_format", "-show_streams", input.toString());
    }

    public static ProbeResult probe(String ffprobeBinary, Path input)
            throws IOException, InterruptedException {
        var result = ProcessRunner.run(command(ffprobeBinary, input), Duration.ofSeconds(30));
        if (result.exitCode() != 0) {
            throw new IOException("ffprobe failed (" + result.exitCode() + "): " + result.stderr());
        }
        return parse(result.stdout());
    }

    public static ProbeResult parse(String json) {
        return MAPPER.readValue(json, ProbeResult.class);
    }
}
