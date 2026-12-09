package com.geekyhacker.gc;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CollectorSelectionTest {

    private static final long MB = 1024L * 1024L;

    @Test
    void singleCpuFollowsJdkVersion() throws Exception {
        String expected = Runtime.version().feature() >= 27 ? "G1" : "Serial";

        String collector = ChildJvm.collectorFor("-XX:ActiveProcessorCount=1", "-Xmx256m");

        assertEquals(expected, collector);
    }

    @Test
    void explicitSerialAlwaysWins() throws Exception {
        assertEquals("Serial",
                ChildJvm.collectorFor("-XX:+UseSerialGC", "-XX:ActiveProcessorCount=4"));
    }

    @Test
    void explicitG1AlwaysWins() throws Exception {
        assertEquals("G1",
                ChildJvm.collectorFor("-XX:+UseG1GC", "-XX:ActiveProcessorCount=1"));
    }

    @Test
    void legacyRuleFallsBackToSerialOnSmallContainers() {
        assertEquals("Serial", LegacyErgonomics.collectorBeforeJep523(1, 4096 * MB));
        assertEquals("Serial", LegacyErgonomics.collectorBeforeJep523(4, 1024 * MB));
        assertEquals("G1", LegacyErgonomics.collectorBeforeJep523(2, 2048 * MB));
        assertEquals("G1", LegacyErgonomics.collectorWithJep523());
    }
}
