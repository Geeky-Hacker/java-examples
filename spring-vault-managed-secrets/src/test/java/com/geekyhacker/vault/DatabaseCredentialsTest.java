package com.geekyhacker.vault;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.vault.core.lease.SecretsRegistry;
import org.springframework.vault.core.lease.domain.Lease;
import org.springframework.vault.core.lease.domain.RequestedSecret;
import org.springframework.vault.core.lease.event.LeaseListener;
import org.springframework.vault.core.lease.event.SecretLeaseCreatedEvent;

class DatabaseCredentialsTest {

  private static final String PATH = "database/creds/my-role";

  private Connection adminConnection;
  private HikariDataSource dataSource;

  @BeforeEach
  void setUp() throws SQLException {
    // Only an admin may use DB_CLOSE_DELAY, so we keep one admin connection open
    // to make sure the in-memory database lives as long as the test.
    String url = "jdbc:h2:mem:rotation_" + UUID.randomUUID();
    adminConnection = DriverManager.getConnection(url, "sa", "");
    try (Statement statement = adminConnection.createStatement()) {
      statement.execute("CREATE USER v_app_1 PASSWORD 'first-secret'");
      statement.execute("CREATE USER v_app_2 PASSWORD 'second-secret'");
    }

    HikariConfig config = new HikariConfig();
    config.setJdbcUrl(url);
    config.setUsername("v_app_1");
    config.setPassword("first-secret");
    config.setMaximumPoolSize(2);
    config.setMinimumIdle(0);
    dataSource = new HikariDataSource(config);
  }

  @AfterEach
  void tearDown() throws SQLException {
    if (dataSource != null) {
      dataSource.close();
    }
    if (adminConnection != null) {
      adminConnection.close();
    }
  }

  @Test
  void registersSecretUnderDeclaredPath() {
    CapturingRegistry registry = new CapturingRegistry();

    DatabaseCredentials.managedSecret(PATH, dataSource).registerSecret(registry);

    assertNotNull(registry.listener);
    assertEquals(PATH, registry.secret.getPath());
  }

  @Test
  void appliesRotatedCredentialsToPool() throws SQLException {
    CapturingRegistry registry = new CapturingRegistry();
    DatabaseCredentials.managedSecret(PATH, dataSource).registerSecret(registry);

    assertEquals("V_APP_1", currentUser());

    registry.listener.onLeaseEvent(new SecretLeaseCreatedEvent(
        registry.secret,
        Lease.of("database/creds/my-role/abc", Duration.ofMinutes(1), true),
        Map.of("username", "v_app_2", "password", "second-secret")));

    assertEquals("V_APP_2", currentUser());
  }

  private String currentUser() throws SQLException {
    try (Connection connection = dataSource.getConnection();
         Statement statement = connection.createStatement();
         ResultSet result = statement.executeQuery("SELECT CURRENT_USER")) {
      result.next();
      return result.getString(1);
    }
  }

  static final class CapturingRegistry implements SecretsRegistry {

    RequestedSecret secret;
    LeaseListener listener;

    @Override
    public void register(RequestedSecret secret) {
      throw new UnsupportedOperationException();
    }

    @Override
    public void register(RequestedSecret secret, LeaseListener listener) {
      this.secret = secret;
      this.listener = listener;
    }

    @Override
    public boolean unregister(RequestedSecret secret) {
      return false;
    }
  }
}
