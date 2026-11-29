package com.geekyhacker.jvmmemory;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GcLogAnalyzer {

    private static final Pattern PAUSE = Pattern.compile(
            "Pause (Young|Full|Remark|Cleanup)\\b.*?(\\d+)M->(\\d+)M\\((\\d+)M\\)\\s+([\\d.]+)ms");

    private GcLogAnalyzer() {
    }

    public static GcSummary analyze(List<String> lines) {
        int pauses = 0;
        int fullGcs = 0;
        double maxPauseMs = 0;
        long lastAfter = 0;
        long lastCapacity = 0;
        for (String line : lines) {
            Matcher m = PAUSE.matcher(line);
            if (!m.find()) {
                continue;
            }
            pauses++;
            if (m.group(1).equals("Full")) {
                fullGcs++;
            }
            lastAfter = Long.parseLong(m.group(3));
            lastCapacity = Long.parseLong(m.group(4));
            maxPauseMs = Math.max(maxPauseMs, Double.parseDouble(m.group(5)));
        }
        return new GcSummary(pauses, fullGcs, maxPauseMs, lastAfter, lastCapacity);
    }
}
