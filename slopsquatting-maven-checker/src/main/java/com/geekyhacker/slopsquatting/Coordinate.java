package com.geekyhacker.slopsquatting;

public record Coordinate(String groupId, String artifactId, String version) {

  public String key() {
    return groupId + ":" + artifactId;
  }

  @Override
  public String toString() {
    return version == null ? key() : key() + ":" + version;
  }
}
