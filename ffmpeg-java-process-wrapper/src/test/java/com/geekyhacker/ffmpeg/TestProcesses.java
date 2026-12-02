package com.geekyhacker.ffmpeg;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

final class TestProcesses {

    private TestProcesses() {
    }

    /** Builds a command that starts a helper class in a fresh JVM. */
    static List<String> javaCommand(Class<?> mainClass, String... args) {
        List<String> command = new ArrayList<>();
        command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add(mainClass.getName());
        command.addAll(List.of(args));
        return command;
    }
}
