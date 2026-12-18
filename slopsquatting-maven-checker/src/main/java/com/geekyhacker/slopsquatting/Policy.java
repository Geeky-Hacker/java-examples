package com.geekyhacker.slopsquatting;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

public record Policy(Set<String> trustedGroupPrefixes, int minReleases, Duration newPackageWindow) {

  public static Policy defaults() {
    return new Policy(
        Set.of("org.springframework", "org.apache", "com.fasterxml.jackson", "org.junit",
            "org.slf4j", "ch.qos.logback", "org.hibernate", "io.netty", "jakarta"),
        3,
        Duration.ofDays(30));
  }

  public Policy withTrusted(Iterable<String> extraPrefixes) {
    Set<String> merged = new HashSet<>(trustedGroupPrefixes);
    for (String prefix : extraPrefixes) {
      String trimmed = prefix.trim();
      if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
        merged.add(trimmed);
      }
    }
    return new Policy(Set.copyOf(merged), minReleases, newPackageWindow);
  }

  public boolean isTrusted(String groupId) {
    return trustedGroupPrefixes.stream()
        .anyMatch(prefix -> groupId.equals(prefix) || groupId.startsWith(prefix + "."));
  }
}
