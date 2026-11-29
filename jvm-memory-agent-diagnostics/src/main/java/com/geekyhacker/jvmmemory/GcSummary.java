package com.geekyhacker.jvmmemory;

public record GcSummary(int pauses, int fullGcs, double maxPauseMs, long lastAfterMb, long lastCapacityMb) {

    public boolean looksLikeLeak() {
        return fullGcs >= 3 && lastCapacityMb > 0 && lastAfterMb >= lastCapacityMb * 0.9;
    }

    public String describe() {
        return "GC pauses=" + pauses
                + ", Full GC count=" + fullGcs
                + ", longest pause=" + maxPauseMs + "ms"
                + ", heap after last GC=" + lastAfterMb + "M of " + lastCapacityMb + "M"
                + ", possible leak=" + looksLikeLeak();
    }
}
