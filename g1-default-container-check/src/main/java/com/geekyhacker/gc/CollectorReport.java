package com.geekyhacker.gc;

import com.sun.management.HotSpotDiagnosticMXBean;

import java.lang.management.ManagementFactory;
import java.util.List;

/**
 * Prints the garbage collector the running JVM selected.
 */
public final class CollectorReport {

    private static final List<String> FLAGS = List.of(
            "UseG1GC", "UseSerialGC", "UseParallelGC", "UseZGC", "UseShenandoahGC");

    private CollectorReport() {
    }

    public static String selectedCollector() {
        HotSpotDiagnosticMXBean bean =
                ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class);
        for (String flag : FLAGS) {
            try {
                if (Boolean.parseBoolean(bean.getVMOption(flag).getValue())) {
                    return flag.substring(3, flag.length() - 2);
                }
            } catch (IllegalArgumentException e) {
                // flag does not exist in this JVM build
            }
        }
        return "Unknown";
    }

    public static void main(String[] args) {
        Runtime runtime = Runtime.getRuntime();
        System.out.println("jdk=" + Runtime.version().feature());
        System.out.println("cpus=" + runtime.availableProcessors());
        System.out.println("maxHeapMb=" + runtime.maxMemory() / (1024 * 1024));
        System.out.println("collector=" + selectedCollector());
    }
}
