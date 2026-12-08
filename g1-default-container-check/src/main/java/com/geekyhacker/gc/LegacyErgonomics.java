package com.geekyhacker.gc;

/**
 * The "server class machine" rule used before JEP 523 (JDK 9 to JDK 26):
 * at least 2 CPUs and at least 2 GB of memory minus a 256 MB allowance.
 */
public final class LegacyErgonomics {

    static final int SERVER_PROCESSORS = 2;
    static final long MB = 1024L * 1024L;
    static final long SERVER_MEMORY_BYTES = 2048 * MB - 256 * MB;

    private LegacyErgonomics() {
    }

    public static boolean isServerClassMachine(int cpus, long physicalMemoryBytes) {
        return cpus >= SERVER_PROCESSORS && physicalMemoryBytes >= SERVER_MEMORY_BYTES;
    }

    /** Collector chosen by default before JEP 523. */
    public static String collectorBeforeJep523(int cpus, long physicalMemoryBytes) {
        return isServerClassMachine(cpus, physicalMemoryBytes) ? "G1" : "Serial";
    }

    /** Collector chosen by default with JEP 523 (JDK 27+). */
    public static String collectorWithJep523() {
        return "G1";
    }
}
