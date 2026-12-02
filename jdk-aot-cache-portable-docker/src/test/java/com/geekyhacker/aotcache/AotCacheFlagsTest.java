package com.geekyhacker.aotcache;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AotCacheFlagsTest {

    @ParameterizedTest
    @ValueSource(strings = {"25", "25.0.1", "25.0.5"})
    void disablesAdapterCachingOnJdk25(String version) {
        List<String> flags = AotCacheFlags.assemblyFlags(Runtime.Version.parse(version));

        assertEquals("-XX:+UnlockDiagnosticVMOptions", flags.get(0));
        assertEquals("-XX:-AOTAdapterCaching", flags.get(1));
        assertTrue(flags.contains("-XX:AOTMode=create"));
    }

    @Test
    void doesNotPassUnknownFlagOnOtherJdks() {
        List<String> flags = AotCacheFlags.assemblyFlags(Runtime.Version.parse("24.0.2"));

        assertFalse(flags.contains("-XX:-AOTAdapterCaching"));
        assertTrue(flags.contains("-XX:AOTCache=app.aot"));
    }

    @Test
    void generatesMultiStageDockerfile() {
        String dockerfile = DockerfileGenerator.generate(
                "eclipse-temurin:25-jre-alpine", "master.jar", Runtime.Version.parse("25.0.1"));

        assertTrue(dockerfile.contains("FROM eclipse-temurin:25-jre-alpine AS training"));
        assertTrue(dockerfile.contains("-XX:AOTMode=record -XX:AOTConfiguration=app.aotconf"));
        assertTrue(dockerfile.contains("-XX:-AOTAdapterCaching -XX:AOTMode=create"));
        assertTrue(dockerfile.contains("ENTRYPOINT [\"java\", \"-XX:AOTCache=app.aot\", \"-jar\", \"master.jar\"]"));
    }
}
