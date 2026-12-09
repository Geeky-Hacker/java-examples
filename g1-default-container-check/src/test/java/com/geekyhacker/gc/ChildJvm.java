package com.geekyhacker.gc;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Starts a fresh JVM with the given flags and returns the collector it selected.
 */
final class ChildJvm {

    private ChildJvm() {
    }

    static String collectorFor(String... jvmFlags) throws IOException, InterruptedException {
        Path java = Path.of(System.getProperty("java.home"), "bin", "java");
        String classes;
        try {
            classes = Path.of(CollectorReport.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI()).toString();
        } catch (java.net.URISyntaxException e) {
            throw new IOException(e);
        }

        List<String> command = new ArrayList<>();
        command.add(java.toString());
        command.addAll(List.of(jvmFlags));
        command.add("-cp");
        command.add(classes);
        command.add(CollectorReport.class.getName());

        Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (!process.waitFor(60, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            throw new IOException("child JVM timed out");
        }
        return output.lines()
                .filter(line -> line.startsWith("collector="))
                .map(line -> line.substring("collector=".length()))
                .findFirst()
                .orElseThrow(() -> new IOException("No collector line in output: " + output));
    }
}
