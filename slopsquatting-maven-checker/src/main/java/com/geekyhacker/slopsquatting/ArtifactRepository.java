package com.geekyhacker.slopsquatting;

import java.io.IOException;
import java.util.Optional;

public interface ArtifactRepository {

  /** Returns empty when the artifact does not exist in the repository. */
  Optional<ArtifactInfo> lookup(String groupId, String artifactId) throws IOException;
}
