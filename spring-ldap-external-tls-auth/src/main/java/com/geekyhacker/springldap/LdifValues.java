package com.geekyhacker.springldap;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Manual mitigation for CVE-2026-59485 on versions without the fix: encode values the way RFC 2849 requires.
 */
public final class LdifValues {

    private LdifValues() {
    }

    public static boolean needsBase64(String value) {
        if (value.isEmpty()) {
            return false;
        }
        char first = value.charAt(0);
        if (first == ' ' || first == ':' || first == '<') {
            return true;
        }
        return value.chars().anyMatch(c -> c == 0 || c == '\n' || c == '\r');
    }

    public static String line(String attribute, String value) {
        if (needsBase64(value)) {
            String encoded = Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
            return attribute + ":: " + encoded;
        }
        return attribute + ": " + value;
    }
}
