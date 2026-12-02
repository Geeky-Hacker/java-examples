package com.geekyhacker.aotcache;

import java.util.ArrayList;
import java.util.List;

public final class AotCacheFlags {

    public static final String CONFIGURATION = "app.aotconf";
    public static final String CACHE = "app.aot";

    private AotCacheFlags() {
    }

    public static List<String> recordFlags() {
        return List.of("-XX:AOTMode=record", "-XX:AOTConfiguration=" + CONFIGURATION);
    }

    /**
     * Flags for the assembly step. On JDK 25 the adapter caching is switched off, so the cache
     * contains no CPU-specific machine code. The flag is a diagnostic one, hence the unlock flag.
     */
    public static List<String> assemblyFlags(Runtime.Version jdk) {
        List<String> flags = new ArrayList<>();
        if (jdk.feature() == 25) {
            flags.add("-XX:+UnlockDiagnosticVMOptions");
            flags.add("-XX:-AOTAdapterCaching");
        }
        flags.add("-XX:AOTMode=create");
        flags.add("-XX:AOTConfiguration=" + CONFIGURATION);
        flags.add("-XX:AOTCache=" + CACHE);
        return List.copyOf(flags);
    }

    public static List<String> runFlags() {
        return List.of("-XX:AOTCache=" + CACHE);
    }
}
