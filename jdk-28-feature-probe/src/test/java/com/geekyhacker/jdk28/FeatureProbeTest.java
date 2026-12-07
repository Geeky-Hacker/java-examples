package com.geekyhacker.jdk28;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class FeatureProbeTest {

    @Test
    void detectsExistingClassAndMethod() {
        Feature feature = new Feature(0, "String.valueOf", "final", "java.lang.String", "valueOf");

        assertTrue(FeatureProbe.isAvailable(feature));
    }

    @Test
    void reportsMissingClass() {
        Feature feature = new Feature(0, "Nope", "final", "com.example.DoesNotExist", null);

        assertFalse(FeatureProbe.isAvailable(feature));
    }

    @Test
    void reportsMissingMethodOnExistingClass() {
        Feature feature = new Feature(0, "Nope", "final", "java.lang.String", "noSuchMethod");

        assertFalse(FeatureProbe.isAvailable(feature));
    }

    @Test
    void reportContainsEveryFeature() {
        String report = FeatureProbe.report(FeatureProbe.JDK_28_FEATURES);

        for (Feature feature : FeatureProbe.JDK_28_FEATURES) {
            assertTrue(report.contains("JEP " + feature.jep()), report);
        }
    }

    @Test
    void finalFeaturesArePresentOnJdk28OrNewer() {
        assumeTrue(Runtime.version().feature() >= 28, "requires JDK 28 or newer");

        List<Feature> finals = FeatureProbe.JDK_28_FEATURES.stream()
                .filter(feature -> feature.status().equals("final"))
                .toList();

        for (Feature feature : finals) {
            assertTrue(FeatureProbe.isAvailable(feature), feature.name());
        }
    }
}
