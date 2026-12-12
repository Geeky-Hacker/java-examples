package com.geekyhacker.gradleaudit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BuildAuditorTest {

    @TempDir
    Path project;

    private void write(String relativePath, String content) throws IOException {
        Path file = project.resolve(relativePath);
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }

    private void wrapper(String version, boolean withChecksum) throws IOException {
        String content = "distributionUrl=https\\://services.gradle.org/distributions/gradle-" + version + "-bin.zip\n"
                + (withChecksum ? "distributionSha256Sum=abc123\n" : "");
        write("gradle/wrapper/gradle-wrapper.properties", content);
    }

    private Set<String> ids() throws IOException {
        return new BuildAuditor().audit(project).stream().map(Finding::id).collect(Collectors.toSet());
    }

    @Test
    void cleanProjectHasNoFindings() throws IOException {
        wrapper("9.9.4", true);
        write("gradle/verification-metadata.xml", "<verification-metadata/>");
        write("build.gradle.kts", "plugins { java }\n");

        assertEquals(List.of(), new BuildAuditor().audit(project));
    }

    @Test
    void flagsOldWrapperAndMissingChecksum() throws IOException {
        wrapper("8.5", false);
        write("gradle/verification-metadata.xml", "<verification-metadata/>");

        Set<String> ids = ids();

        assertTrue(ids.contains("wrapper-version"));
        assertTrue(ids.contains("wrapper-checksum"));
    }

    @Test
    void flagsSftpIncludeModuleAndDynamicCatalog() throws IOException {
        wrapper("9.9.4", true);
        write("build.gradle.kts", """
                repositories {
                    maven { url = uri("sftp://repo.example.com/maven") }
                    exclusiveContent {
                        forRepository { mavenCentral() }
                        filter { includeModule("com.example", "lib") }
                    }
                }
                """);
        write("settings.gradle.kts", """
                dependencyResolutionManagement {
                    versionCatalogs {
                        create("libs") { from("com.example:catalog:1.+") }
                    }
                }
                """);

        Set<String> ids = ids();

        assertTrue(ids.contains("sftp-repository"));
        assertTrue(ids.contains("include-module"));
        assertTrue(ids.contains("dynamic-catalog"));
        assertTrue(ids.contains("verification-metadata"));
    }

    @Test
    void pinnedCatalogAndIncludeModuleByRegexAreNotFlagged() throws IOException {
        wrapper("9.9.4", true);
        write("gradle/verification-metadata.xml", "<verification-metadata/>");
        write("settings.gradle.kts", "from(\"com.example:catalog:1.4.2\")\nincludeModuleByRegex(\"com\\\\.example\", \"lib\")\n");

        assertEquals(Set.of(), ids());
    }

    @Test
    void flagsDaemonRegistryPropertyAndCommittedRegistry() throws IOException {
        wrapper("9.9.4", true);
        write("gradle/verification-metadata.xml", "<verification-metadata/>");
        write("gradle.properties", "org.gradle.daemon.registry.base=/tmp/evil\n");
        write("sub/daemon/registry.bin", "x");

        Set<String> ids = ids();

        assertTrue(ids.contains("daemon-registry-base"));
        assertTrue(ids.contains("committed-registry"));
    }

    @Test
    void mentionsPrecompiledScriptPluginsInBuildSrc() throws IOException {
        wrapper("9.9.4", true);
        write("gradle/verification-metadata.xml", "<verification-metadata/>");
        write("buildSrc/src/main/kotlin/conventions.gradle.kts", "plugins { `java-library` }\n");

        assertTrue(ids().contains("precompiled-script-plugins"));
    }
}
