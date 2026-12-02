package com.geekyhacker.aotcache;

import java.util.List;

public final class DockerfileGenerator {

    private DockerfileGenerator() {
    }

    public static String generate(String baseImage, String jarName, Runtime.Version jdk) {
        return """
                FROM %1$s AS training
                WORKDIR /application
                COPY %2$s %2$s
                RUN java %3$s -Dspring.context.exit=onRefresh -jar %2$s
                RUN java %4$s -jar %2$s

                FROM %1$s
                WORKDIR /application
                COPY --from=training /application/%2$s /application/%5$s ./
                ENTRYPOINT ["java", "%6$s", "-jar", "%2$s"]
                """.formatted(
                baseImage,
                jarName,
                join(AotCacheFlags.recordFlags()),
                join(AotCacheFlags.assemblyFlags(jdk)),
                AotCacheFlags.CACHE,
                String.join("\", \"", AotCacheFlags.runFlags()));
    }

    private static String join(List<String> flags) {
        return String.join(" ", flags);
    }
}
