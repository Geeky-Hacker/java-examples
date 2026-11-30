package com.geekyhacker.jvmmemory;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalyzersTest {

    static final List<String> GC_LOG = List.of(
            "[0.512s][info][gc] GC(0) Pause Young (Normal) (G1 Evacuation Pause) 25M->20M(64M) 3.100ms",
            "[1.000s][info][gc] GC(1) Pause Full (Allocation Failure) 60M->58M(64M) 25.500ms",
            "[1.200s][info][gc] GC(2) Pause Full (Allocation Failure) 60M->59M(64M) 30.250ms",
            "[1.400s][info][gc] GC(3) Pause Full (Allocation Failure) 62M->62M(64M) 41.000ms",
            "[1.500s][info][gc] some unrelated line");

    @Test
    void gcLogIsParsedAndLeakDetected() {
        GcSummary summary = GcLogAnalyzer.analyze(GC_LOG);

        assertEquals(4, summary.pauses());
        assertEquals(3, summary.fullGcs());
        assertEquals(41.0, summary.maxPauseMs());
        assertEquals(62, summary.lastAfterMb());
        assertTrue(summary.looksLikeLeak());
    }

    @Test
    void healthyGcLogIsNotFlagged() {
        GcSummary summary = GcLogAnalyzer.analyze(List.of(
                "[0.5s][info][gc] GC(0) Pause Young (Normal) (G1 Evacuation Pause) 25M->4M(64M) 3.1ms"));

        assertFalse(summary.looksLikeLeak());
    }

    @Test
    void nmtOutputIsParsed() {
        List<String> nmt = List.of(
                "Total: reserved=1500000KB, committed=300000KB",
                "-                 Java Heap (reserved=65536KB, committed=65536KB)",
                "-                     Class (reserved=1048576KB, committed=8000KB)",
                "-                    Thread (reserved=20000KB, committed=1MB)");

        List<NmtAnalyzer.Entry> entries = NmtAnalyzer.parse(nmt);

        assertEquals(3, entries.size());
        assertEquals(1024, entries.get(2).committedKb());
        assertTrue(NmtAnalyzer.describeTop(nmt, 1).contains("Java Heap=64MB committed"));
    }

    @Test
    void histogramIsParsed() {
        List<String> histogram = List.of(
                " num     #instances         #bytes  class name (module)",
                "-------------------------------------------------------",
                "   1:            60       62914560  [B (java.base@21)",
                "   2:          1200          57600  java.lang.String (java.base@21)",
                "Total          1260       62972160");

        List<HeapHistogramAnalyzer.Row> rows = HeapHistogramAnalyzer.parse(histogram);

        assertEquals(2, rows.size());
        assertEquals("[B", rows.get(0).className());
        assertTrue(HeapHistogramAnalyzer.describeTop(histogram, 1).contains("[B=60MB in 60 instances"));
    }
}
