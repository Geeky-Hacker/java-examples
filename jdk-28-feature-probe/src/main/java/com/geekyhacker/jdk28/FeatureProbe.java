package com.geekyhacker.jdk28;

import java.util.Arrays;
import java.util.List;

public final class FeatureProbe {

    public static final List<Feature> JDK_28_FEATURES = List.of(
            new Feature(542, "PEM encodings", "final", "java.security.PEMEncoder", "encodeToString"),
            new Feature(543, "Structured concurrency", "final", "java.util.concurrent.StructuredTaskScope", "open"),
            new Feature(401, "Value objects", "preview", "java.util.Objects", "hasIdentity"),
            new Feature(547, "Lazy constants", "preview", "java.lang.LazyConstant", null),
            new Feature(540, "Simple JSON API", "incubator", "jdk.incubator.json.Json", "parse"),
            new Feature(548, "Vector API Float16", "incubator", "jdk.incubator.vector.Float16", null));

    private FeatureProbe() {
    }

    public static boolean isAvailable(Feature feature) {
        try {
            Class<?> type = Class.forName(feature.className(), false, FeatureProbe.class.getClassLoader());
            if (feature.methodName() == null) {
                return true;
            }
            return Arrays.stream(type.getMethods())
                    .anyMatch(method -> method.getName().equals(feature.methodName()));
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    public static String report(List<Feature> features) {
        StringBuilder report = new StringBuilder();
        report.append("Running on JDK ").append(Runtime.version().feature()).append(System.lineSeparator());
        for (Feature feature : features) {
            report.append(String.format("JEP %d %-24s %-10s %s%n",
                    feature.jep(),
                    feature.name(),
                    feature.status(),
                    isAvailable(feature) ? "present" : "missing"));
        }
        return report.toString();
    }

    public static void main(String[] args) {
        System.out.print(report(JDK_28_FEATURES));
    }
}
