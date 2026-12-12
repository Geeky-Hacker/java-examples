package com.geekyhacker.gradleaudit;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;
import java.io.Reader;

public class BuildAuditor {

    private static final Set<String> SKIPPED_DIRECTORIES = Set.of(".git", ".gradle", "build", "node_modules");

    private static final Pattern INCLUDE_MODULE = Pattern.compile("\\bincludeModule\\s*\\(");
    private static final Pattern DYNAMIC_CATALOG =
            Pattern.compile("from\\(\\s*\"[^\"]*(\\+|latest\\.|-SNAPSHOT)[^\"]*\"\\s*\\)");

    public List<Finding> audit(Path root) throws IOException {
        List<Finding> findings = new ArrayList<>();
        List<Path> files = listFiles(root);

        checkWrapper(root, findings);
        checkGradleProperties(root, findings);
        checkCommittedRegistry(root, files, findings);
        checkBuildFiles(root, files, findings);
        checkVerificationMetadata(root, findings);
        checkPrecompiledScriptPlugins(root, files, findings);
        return findings;
    }

    private void checkWrapper(Path root, List<Finding> findings) throws IOException {
        Path wrapper = root.resolve("gradle/wrapper/gradle-wrapper.properties");
        if (!Files.isRegularFile(wrapper)) {
            findings.add(new Finding(Severity.INFO, "wrapper-missing",
                    "No Gradle wrapper found, check the Gradle version installed on the machine"));
            return;
        }
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(wrapper)) {
            properties.load(reader);
        }
        String url = properties.getProperty("distributionUrl", "");
        Optional<GradleVersion> version = GradleVersion.fromDistributionUrl(url);
        if (version.isEmpty()) {
            findings.add(new Finding(Severity.INFO, "wrapper-version",
                    "Could not read the Gradle version from distributionUrl: " + url));
        } else if (!version.get().isFixed()) {
            findings.add(new Finding(Severity.HIGH, "wrapper-version",
                    "Gradle " + version.get() + " is affected, upgrade to 9.9.4 (or 8.14.9)"));
        }
        if (properties.getProperty("distributionSha256Sum") == null) {
            findings.add(new Finding(Severity.MEDIUM, "wrapper-checksum",
                    "distributionSha256Sum is not set in gradle-wrapper.properties"));
        }
    }

    private void checkGradleProperties(Path root, List<Finding> findings) throws IOException {
        Path properties = root.resolve("gradle.properties");
        if (Files.isRegularFile(properties)
                && Files.readString(properties).contains("org.gradle.daemon.registry.base")) {
            findings.add(new Finding(Severity.HIGH, "daemon-registry-base",
                    "gradle.properties sets org.gradle.daemon.registry.base. "
                            + "A project has no reason to set it, do not run Gradle on this code"));
        }
    }

    private void checkCommittedRegistry(Path root, List<Path> files, List<Finding> findings) {
        for (Path file : files) {
            if (file.getFileName().toString().equals("registry.bin")) {
                findings.add(new Finding(Severity.HIGH, "committed-registry",
                        root.relativize(file) + " is a committed daemon registry"));
            }
        }
    }

    private void checkBuildFiles(Path root, List<Path> files, List<Finding> findings) throws IOException {
        for (Path file : files) {
            String name = file.getFileName().toString();
            if (!name.endsWith(".gradle") && !name.endsWith(".gradle.kts")) {
                continue;
            }
            List<String> lines = Files.readAllLines(file);
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                String where = root.relativize(file) + ":" + (i + 1);
                if (line.contains("sftp://")) {
                    findings.add(new Finding(Severity.HIGH, "sftp-repository",
                            where + " declares an sftp:// repository, host keys were not verified before the fix"));
                }
                if (INCLUDE_MODULE.matcher(line).find()) {
                    findings.add(new Finding(Severity.MEDIUM, "include-module",
                            where + " uses includeModule, patterns are literal after the fix, "
                                    + "use includeModuleByRegex for regular expressions"));
                }
                if (DYNAMIC_CATALOG.matcher(line).find()) {
                    findings.add(new Finding(Severity.HIGH, "dynamic-catalog",
                            where + " imports a version catalog with a dynamic version, pin a reviewed version"));
                }
            }
        }
    }

    private void checkVerificationMetadata(Path root, List<Finding> findings) {
        if (!Files.isRegularFile(root.resolve("gradle/verification-metadata.xml"))) {
            findings.add(new Finding(Severity.MEDIUM, "verification-metadata",
                    "Dependency verification is not enabled (gradle/verification-metadata.xml is missing)"));
        }
    }

    private void checkPrecompiledScriptPlugins(Path root, List<Path> files, List<Finding> findings) {
        Path buildSrc = root.resolve("buildSrc");
        boolean found = files.stream()
                .anyMatch(f -> f.startsWith(buildSrc) && f.getFileName().toString().endsWith(".gradle.kts")
                        && !f.getFileName().toString().equals("build.gradle.kts")
                        && !f.getFileName().toString().equals("settings.gradle.kts"));
        if (found) {
            findings.add(new Finding(Severity.INFO, "precompiled-script-plugins",
                    "buildSrc has precompiled script plugins, exposed to the Critical Kotlin DSL accessor "
                            + "advisory until you upgrade"));
        }
    }

    private List<Path> listFiles(Path root) throws IOException {
        List<Path> files = new ArrayList<>();
        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                if (!dir.equals(root) && SKIPPED_DIRECTORIES.contains(dir.getFileName().toString())) {
                    return FileVisitResult.SKIP_SUBTREE;
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                files.add(file);
                return FileVisitResult.CONTINUE;
            }
        });
        return files;
    }
}
