package com.geekyhacker.gradleaudit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GradleVersionTest {

    private static GradleVersion parse(String version) {
        return GradleVersion.fromDistributionUrl(
                "https\\://services.gradle.org/distributions/gradle-" + version + "-bin.zip").orElseThrow();
    }

    @Test
    void parsesVersionFromDistributionUrl() {
        assertEquals(new GradleVersion(8, 14, 3), parse("8.14.3"));
        assertEquals(new GradleVersion(9, 0, 0), parse("9.0"));
    }

    @Test
    void fixedVersionsAreRecognised() {
        assertTrue(parse("9.9.4").isFixed());
        assertTrue(parse("9.10.0").isFixed());
        assertTrue(parse("8.14.9").isFixed());
    }

    @Test
    void affectedVersionsAreRecognised() {
        assertFalse(parse("9.9.3").isFixed());
        assertFalse(parse("9.0").isFixed());
        assertFalse(parse("8.14.8").isFixed());
        assertFalse(parse("7.6.4").isFixed());
    }
}
