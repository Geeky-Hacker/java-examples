package com.geekyhacker.jvmmemory;

import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Parses the output of jcmd VM.native_memory summary.
 */
public final class NmtAnalyzer {

    public record Entry(String name, long committedKb) {
    }

    private static final Pattern ENTRY = Pattern.compile(
            "^\\s*-\\s+(.+?)\\s+\\(reserved=(\\d+)(KB|MB|GB),\\s*committed=(\\d+)(KB|MB|GB)\\)");

    private NmtAnalyzer() {
    }

    public static List<Entry> parse(List<String> lines) {
        return lines.stream()
                .map(ENTRY::matcher)
                .filter(Matcher::find)
                .map(m -> new Entry(m.group(1), toKb(Long.parseLong(m.group(4)), m.group(5))))
                .toList();
    }

    public static String describeTop(List<String> lines, int limit) {
        List<Entry> entries = parse(lines);
        if (entries.isEmpty()) {
            return "No NMT entries found";
        }
        return entries.stream()
                .sorted(Comparator.comparingLong(Entry::committedKb).reversed())
                .limit(limit)
                .map(e -> e.name() + "=" + e.committedKb() / 1024 + "MB committed")
                .collect(Collectors.joining(", ", "Top native memory: ", ""));
    }

    private static long toKb(long value, String unit) {
        return switch (unit) {
            case "MB" -> value * 1024;
            case "GB" -> value * 1024 * 1024;
            default -> value;
        };
    }
}
