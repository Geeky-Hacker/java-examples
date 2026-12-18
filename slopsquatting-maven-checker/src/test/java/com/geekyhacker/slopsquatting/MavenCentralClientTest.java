package com.geekyhacker.slopsquatting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MavenCentralClientTest {

  private static final String METADATA = """
      <?xml version="1.0" encoding="UTF-8"?>
      <metadata>
        <groupId>org.example</groupId>
        <artifactId>real</artifactId>
        <versioning>
          <latest>1.2.0</latest>
          <release>1.2.0</release>
          <versions>
            <version>1.0.0</version>
            <version>1.1.0</version>
            <version>1.2.0</version>
          </versions>
          <lastUpdated>20261127112440</lastUpdated>
        </versioning>
      </metadata>
      """;

  private HttpServer server;
  private MavenCentralClient client;

  @BeforeEach
  void start() throws IOException {
    server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    server.createContext("/maven2/", exchange -> {
      String path = exchange.getRequestURI().getPath();
      if (path.equals("/maven2/org/example/real/maven-metadata.xml")) {
        byte[] body = METADATA.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
          out.write(body);
        }
      } else if (path.contains("/broken/")) {
        exchange.sendResponseHeaders(500, -1);
      } else {
        exchange.sendResponseHeaders(404, -1);
      }
      exchange.close();
    });
    server.start();
    client = new MavenCentralClient("http://127.0.0.1:" + server.getAddress().getPort() + "/maven2");
  }

  @AfterEach
  void stop() {
    server.stop(0);
  }

  @Test
  void parsesVersionsAndLastUpdated() throws IOException {
    Optional<ArtifactInfo> info = client.lookup("org.example", "real");

    assertTrue(info.isPresent());
    assertEquals(List.of("1.0.0", "1.1.0", "1.2.0"), info.get().versions());
    assertEquals(Instant.parse("2026-11-27T11:24:40Z"), info.get().lastUpdated());
  }

  @Test
  void missingArtifactIsEmpty() throws IOException {
    assertTrue(client.lookup("com.acme", "fast-json-utils").isEmpty());
  }

  @Test
  void serverErrorsFailLoudly() {
    assertThrows(IOException.class, () -> client.lookup("org.broken", "broken"));
  }

  @Test
  void refusesSuspiciousCoordinates() {
    assertThrows(IOException.class, () -> client.lookup("org.example/../..", "real"));
  }
}
