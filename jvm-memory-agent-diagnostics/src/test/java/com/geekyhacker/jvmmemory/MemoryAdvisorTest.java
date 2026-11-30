package com.geekyhacker.jvmmemory;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MemoryAdvisorTest {

    @TempDir
    Path directory;

    @Test
    void agentCallsToolsAndAnswersFromTheirOutput() throws IOException {
        Files.write(directory.resolve("gc.log"), AnalyzersTest.GC_LOG);
        Files.write(directory.resolve("nmt.txt"), List.of(
                "-                 Java Heap (reserved=65536KB, committed=65536KB)"));
        Files.write(directory.resolve("histogram.txt"), List.of(
                "   1:            60       62914560  [B (java.base@21)"));

        MemoryAdvisor advisor = MemoryAdvisor.create(new FakeChatModel(), directory);

        String answer = advisor.diagnose("Why does my service run out of memory?");

        assertTrue(answer.contains("Full GC count=3"), answer);
        assertTrue(answer.contains("possible leak=true"), answer);
        assertTrue(answer.contains("Java Heap=64MB committed"), answer);
        assertTrue(answer.contains("[B=60MB"), answer);
    }

    @Test
    void missingArtifactsAreReportedNotFatal() {
        MemoryAdvisor advisor = MemoryAdvisor.create(new FakeChatModel(), directory);

        String answer = advisor.diagnose("What is wrong?");

        assertTrue(answer.contains("gc.log not available"), answer);
    }
}
