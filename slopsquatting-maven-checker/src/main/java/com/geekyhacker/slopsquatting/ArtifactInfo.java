package com.geekyhacker.slopsquatting;

import java.time.Instant;
import java.util.List;

public record ArtifactInfo(List<String> versions, Instant lastUpdated) {
}
