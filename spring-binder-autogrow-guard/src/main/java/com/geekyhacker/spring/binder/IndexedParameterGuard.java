package com.geekyhacker.spring.binder;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Stopgap for CVE-2026-123897: rejects request parameters with a large index
 * before they reach a DataBinder. Upgrading Spring Framework is the real fix.
 */
public final class IndexedParameterGuard {

    // Anything with more than nine digits does not match here, so it is rejected separately.
    private static final Pattern INDEX = Pattern.compile("\\[(\\d+)]");

    private IndexedParameterGuard() {
    }

    public static void validate(Map<String, String[]> params, int maxIndex) {
        for (String name : params.keySet()) {
            Matcher matcher = INDEX.matcher(name);
            while (matcher.find()) {
                String digits = matcher.group(1);
                if (digits.length() > 9 || Integer.parseInt(digits) > maxIndex) {
                    throw new IllegalArgumentException("Index too large in parameter: " + name);
                }
            }
        }
    }
}
