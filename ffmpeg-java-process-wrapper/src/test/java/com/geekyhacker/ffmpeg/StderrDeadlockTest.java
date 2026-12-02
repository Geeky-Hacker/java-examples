package com.geekyhacker.ffmpeg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

class StderrDeadlockTest {

    private static final int TWO_MIB = 2 * 1024 * 1024;

    @Test
    void naiveWaitForHangsWhenStderrIsNotDrained() throws Exception {
        Process process = new ProcessBuilder(
                TestProcesses.javaCommand(NoisyChild.class, String.valueOf(TWO_MIB)))
                .start();
        try {
            var stdout = new BufferedReader(new InputStreamReader(process.getInputStream()));
            assertEquals("READY", stdout.readLine());

            // The child is now writing to stderr and nobody reads it
            assertFalse(process.waitFor(2, TimeUnit.SECONDS));
            assertTrue(process.isAlive());
        } finally {
            process.destroyForcibly();
        }
    }

    @Test
    void runnerDrainsBothStreamsAndFinishes() throws Exception {
        var result = ProcessRunner.run(
                TestProcesses.javaCommand(NoisyChild.class, String.valueOf(TWO_MIB)),
                Duration.ofSeconds(30));

        assertEquals(0, result.exitCode());
        assertEquals(TWO_MIB, result.stderr().length());
        assertTrue(result.stdout().contains("DONE"));
    }
}
