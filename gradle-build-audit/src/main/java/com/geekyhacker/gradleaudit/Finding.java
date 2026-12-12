package com.geekyhacker.gradleaudit;

public record Finding(Severity severity, String id, String message) {

    @Override
    public String toString() {
        return "[" + severity + "] " + id + ": " + message;
    }
}
