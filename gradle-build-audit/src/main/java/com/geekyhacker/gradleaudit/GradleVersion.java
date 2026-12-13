package com.geekyhacker.gradleaudit;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record GradleVersion(int major, int minor, int patch) implements Comparable<GradleVersion> {

    private static final Pattern DISTRIBUTION =
            Pattern.compile("gradle-(\\d+)\\.(\\d+)(?:\\.(\\d+))?[^/]*?-(?:bin|all)\\.zip");

    public static Optional<GradleVersion> fromDistributionUrl(String url) {
        Matcher matcher = DISTRIBUTION.matcher(url);
        if (!matcher.find()) {
            return Optional.empty();
        }
        int patch = matcher.group(3) == null ? 0 : Integer.parseInt(matcher.group(3));
        return Optional.of(new GradleVersion(
                Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)), patch));
    }

    /**
     * Fixed means 9.9.4 or later, or 8.14.9 or later on the 8.x line.
     */
    public boolean isFixed() {
        if (major > 9) {
            return true;
        }
        if (major == 9) {
            return compareTo(new GradleVersion(9, 9, 4)) >= 0;
        }
        return major == 8 && compareTo(new GradleVersion(8, 14, 9)) >= 0;
    }

    @Override
    public int compareTo(GradleVersion other) {
        if (major != other.major) {
            return Integer.compare(major, other.major);
        }
        if (minor != other.minor) {
            return Integer.compare(minor, other.minor);
        }
        return Integer.compare(patch, other.patch);
    }

    @Override
    public String toString() {
        return major + "." + minor + "." + patch;
    }
}
