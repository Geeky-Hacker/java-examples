package com.geekyhacker.gradleaudit;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public final class AuditMain {

    private AuditMain() {
    }

    public static void main(String[] args) throws IOException {
        Path root = Path.of(args.length > 0 ? args[0] : ".").toAbsolutePath().normalize();
        List<Finding> findings = new BuildAuditor().audit(root);
        findings.forEach(System.out::println);
        if (findings.stream().anyMatch(f -> f.severity() == Severity.HIGH)) {
            System.exit(1);
        }
    }
}
