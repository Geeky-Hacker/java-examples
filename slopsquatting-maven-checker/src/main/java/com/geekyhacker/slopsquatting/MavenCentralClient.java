package com.geekyhacker.slopsquatting;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;
import java.util.regex.Pattern;

public final class MavenCentralClient implements ArtifactRepository {

  public static final String MAVEN_CENTRAL = "https://repo1.maven.org/maven2/";

  private static final Pattern SAFE_NAME = Pattern.compile("[A-Za-z0-9_.\\-]+");

  private final HttpClient http = HttpClient.newBuilder()
      .connectTimeout(Duration.ofSeconds(10))
      .build();
  private final URI base;

  public MavenCentralClient() {
    this(MAVEN_CENTRAL);
  }

  public MavenCentralClient(String baseUrl) {
    this.base = URI.create(baseUrl.endsWith("/") ? baseUrl : baseUrl + "/");
  }

  @Override
  public Optional<ArtifactInfo> lookup(String groupId, String artifactId) throws IOException {
    if (!SAFE_NAME.matcher(groupId).matches() || !SAFE_NAME.matcher(artifactId).matches()) {
      throw new IOException("Refusing to look up suspicious coordinate " + groupId + ":" + artifactId);
    }
    URI uri = base.resolve(groupId.replace('.', '/') + "/" + artifactId + "/maven-metadata.xml");
    HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(20)).GET().build();
    try {
      HttpResponse<InputStream> response = http.send(request, HttpResponse.BodyHandlers.ofInputStream());
      try (InputStream body = response.body()) {
        if (response.statusCode() == 404) {
          return Optional.empty();
        }
        if (response.statusCode() != 200) {
          throw new IOException("Unexpected status " + response.statusCode() + " for " + uri);
        }
        return Optional.of(MavenMetadata.parse(body));
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IOException("Interrupted while requesting " + uri, e);
    }
  }
}
