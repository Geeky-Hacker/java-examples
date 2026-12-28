package com.geekyhacker.hotswap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import javax.tools.ToolProvider;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@Timeout(value = 60, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class ReloaderTest {

    private static final String ENHANCED = "-XX:+AllowEnhancedClassRedefinition";
    private static final String JAVA = Path.of(System.getProperty("java.home"), "bin", "java").toString();

    @TempDir
    Path output;

    @Test
    void methodBodyChangeKeepsTheObjectState() throws Exception {
        try (var app = Target.start()) {
            assertEquals("Hello, call 1 | at startup [greet] | now [greet]", app.call());

            app.reload(compile("v2"));

            assertEquals("Hi there, call 2 | at startup [greet] | now [greet]", app.call());
        }
    }

    @Test
    void standardRedefinitionRejectsNewMembers() throws Exception {
        try (var app = Target.start()) {
            byte[] changed = compile("v3");

            assertThrows(UnsupportedOperationException.class, () -> app.reload(changed));

            assertEquals("Hello, call 1 | at startup [greet] | now [greet]", app.call());
        }
    }

    @Test
    void enhancedRedefinitionAddsMembersWithoutInitializingThem() throws Exception {
        assumeTrue(supportsEnhancedRedefinition(), "needs JetBrains Runtime");

        try (var app = Target.start(ENHANCED)) {
            app.call();

            app.reload(compile("v3"));

            assertEquals("Hi null, call 2null | at startup [greet] | now [greet, status]", app.call());
        }
    }

    private byte[] compile(String version) throws IOException {
        Path target = output.resolve(version);
        int result = ToolProvider.getSystemJavaCompiler().run(null, null, null,
                "--release", "21", "-d", target.toString(),
                Path.of("versions", version, "Greeter.java").toString());
        assertEquals(0, result);
        return Files.readAllBytes(target.resolve("com/geekyhacker/hotswap/Greeter.class"));
    }

    private static boolean supportsEnhancedRedefinition() throws IOException, InterruptedException {
        return new ProcessBuilder(JAVA, ENHANCED, "-version")
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start()
                .waitFor() == 0;
    }

    /** The application running in its own JVM with the debug agent on a free local port. */
    private record Target(Process process, BufferedReader out, int port) implements AutoCloseable {

        static Target start(String... jvmOptions) throws IOException {
            List<String> command = new ArrayList<>();
            command.add(JAVA);
            command.addAll(List.of(jvmOptions));
            command.add("-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=127.0.0.1:0");
            command.addAll(List.of("-cp", Path.of("target", "classes").toString(), App.class.getName()));

            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            var out = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
            int port = 0;
            String line;
            while ((line = out.readLine()) != null) {
                if (line.startsWith("Listening for transport")) {
                    port = Integer.parseInt(line.substring(line.lastIndexOf(':') + 1).trim());
                } else if (line.startsWith("ready")) {
                    return new Target(process, out, port);
                }
            }
            process.destroyForcibly();
            throw new IllegalStateException("application did not start");
        }

        String call() throws IOException {
            OutputStream in = process.getOutputStream();
            in.write('\n');
            in.flush();
            String line;
            while ((line = out.readLine()) != null) {
                if (line.contains(" | ")) {
                    return line;
                }
            }
            throw new IllegalStateException("application exited");
        }

        void reload(byte[] classBytes) throws Exception {
            Reloader.reload(port, Greeter.class.getName(), classBytes);
        }

        @Override
        public void close() {
            process.destroyForcibly();
        }
    }
}
