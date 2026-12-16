package com.geekyhacker.quarkuspaths;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Approximates the ambiguous request path rules described in Quarkus pull request #59371.
 * Use it to audit logged paths, not to protect an application.
 */
public final class PathAmbiguityChecker {

    private PathAmbiguityChecker() {
    }

    /**
     * @return the reason the path would be rejected, or empty if it looks unambiguous
     */
    public static Optional<String> check(String rawPath) {
        String lower = rawPath.toLowerCase();
        boolean hasMatrix = rawPath.indexOf(';') >= 0 || lower.contains("%3b");
        if (hasMatrix && lower.contains("%2f")) {
            return Optional.of("%2F combined with matrix parameters");
        }
        for (String segment : rawPath.split("/", -1)) {
            String stripped = stripMatrix(segment);
            String decoded = decode(segment);
            for (String variant : List.of(stripped, decoded, stripMatrix(decoded), decode(stripped))) {
                if (variant.indexOf('\\') >= 0) {
                    return Optional.of("backslash after normalization");
                }
                if (variant.indexOf('\0') >= 0) {
                    return Optional.of("NUL after normalization");
                }
                if (!isDot(segment)
                        && Arrays.stream(variant.split("/", -1)).anyMatch(PathAmbiguityChecker::isDot)) {
                    return Optional.of("dot segment after normalization");
                }
            }
        }
        return Optional.empty();
    }

    static boolean isDot(String segment) {
        return segment.equals(".") || segment.equals("..");
    }

    static String stripMatrix(String value) {
        int index = value.indexOf(';');
        return index < 0 ? value : value.substring(0, index);
    }

    static String decode(String value) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '%' && i + 2 < value.length() + 0 && isHex(value.charAt(i + 1)) && isHex(value.charAt(i + 2))) {
                out.write(Integer.parseInt(value.substring(i + 1, i + 3), 16));
                i += 2;
            } else {
                byte[] bytes = String.valueOf(c).getBytes(StandardCharsets.UTF_8);
                out.write(bytes, 0, bytes.length);
            }
        }
        return out.toString(StandardCharsets.UTF_8);
    }

    private static boolean isHex(char c) {
        return Character.digit(c, 16) >= 0;
    }

    /** Reads one request path per line from standard input and prints the ones that would be rejected. */
    public static void main(String[] args) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String path = line.trim();
                check(path).ifPresent(reason -> System.out.println(path + "  ->  " + reason));
            }
        }
    }
}
