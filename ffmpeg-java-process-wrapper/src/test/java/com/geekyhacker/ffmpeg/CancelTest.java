package com.geekyhacker.ffmpeg;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

class CancelTest {

    @Test
    void cancelStopsALongRunningProcess() throws Exception {
        var firstLine = new CountDownLatch(1);
        RunningProcess process = RunningProcess.start(
                TestProcesses.javaCommand(SleepyChild.class),
                line -> firstLine.countDown(),
                line -> { });

        assertTrue(firstLine.await(30, TimeUnit.SECONDS));
        assertTrue(process.isAlive());

        int exit = process.cancel(Duration.ofSeconds(5));

        assertFalse(process.isAlive());
        assertNotEquals(0, exit);
    }
}
