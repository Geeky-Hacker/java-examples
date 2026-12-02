package com.geekyhacker.ffmpeg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class ProgressParserTest {

    @Test
    void emitsOneProgressPerBlockAndKeepsLastValidTime() {
        String output = """
                frame=0
                out_time_us=N/A
                progress=continue
                frame=120
                out_time_us=5000000
                progress=continue
                frame=240
                out_time_us=N/A
                progress=end
                """;

        var parser = new ProgressParser();
        List<ProgressParser.Progress> updates = new ArrayList<>();
        output.lines().forEach(line -> parser.accept(line).ifPresent(updates::add));

        assertEquals(3, updates.size());
        assertEquals(0, updates.get(0).outTimeUs());
        assertEquals(5_000_000, updates.get(1).outTimeUs());
        assertEquals(0.5, updates.get(1).fraction(10.0), 0.0001);
        assertEquals(5_000_000, updates.get(2).outTimeUs());
        assertFalse(updates.get(1).finished());
        assertTrue(updates.get(2).finished());
    }
}
