package com.geekyhacker.jvmmemory;

import dev.langchain4j.agent.tool.Tool;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;

public class DiagnosticsTools {

    private final Path directory;

    public DiagnosticsTools(Path directory) {
        this.directory = directory;
    }

    @Tool("Summarizes the GC log: pauses, full GCs, longest pause and heap occupancy after the last GC")
    public String gcSummary() {
        return read("gc.log", lines -> GcLogAnalyzer.analyze(lines).describe());
    }

    @Tool("Lists the JVM native memory subsystems with the most committed memory, from NMT output")
    public String nativeMemorySummary() {
        return read("nmt.txt", lines -> NmtAnalyzer.describeTop(lines, 5));
    }

    @Tool("Lists the classes that hold the most heap bytes, from a class histogram")
    public String heapHistogram() {
        return read("histogram.txt", lines -> HeapHistogramAnalyzer.describeTop(lines, 5));
    }

    private String read(String fileName, Function<List<String>, String> analyzer) {
        Path file = directory.resolve(fileName);
        if (!Files.isRegularFile(file)) {
            return fileName + " not available";
        }
        try {
            return analyzer.apply(Files.readAllLines(file));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
