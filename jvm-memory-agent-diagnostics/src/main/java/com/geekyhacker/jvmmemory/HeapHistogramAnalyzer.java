package com.geekyhacker.jvmmemory;

import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Parses the output of jcmd GC.class_histogram.
 */
public final class HeapHistogramAnalyzer {

    public record Row(String className, long instances, long bytes) {
    }

    private static final Pattern ROW = Pattern.compile("^\\s*\\d+:\\s+(\\d+)\\s+(\\d+)\\s+(\\S+)");

    private HeapHistogramAnalyzer() {
    }

    public static List<Row> parse(List<String> lines) {
        return lines.stream()
                .map(ROW::matcher)
                .filter(Matcher::find)
                .map(m -> new Row(m.group(3), Long.parseLong(m.group(1)), Long.parseLong(m.group(2))))
                .toList();
    }

    public static String describeTop(List<String> lines, int limit) {
        List<Row> rows = parse(lines);
        if (rows.isEmpty()) {
            return "No histogram rows found";
        }
        return rows.stream()
                .sorted(Comparator.comparingLong(Row::bytes).reversed())
                .limit(limit)
                .map(r -> r.className() + "=" + r.bytes() / (1024 * 1024) + "MB in " + r.instances() + " instances")
                .collect(Collectors.joining(", ", "Top heap classes: ", ""));
    }
}
