package com.geekyhacker.vault;

import com.zaxxer.hikari.HikariConfigMXBean;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import org.springframework.vault.core.lease.ManagedSecret;
import org.springframework.vault.core.lease.ManagedSecret.UsernamePassword;

/**
 * Declares a managed secret that pushes rotating Vault credentials into a HikariCP pool.
 */
public final class DatabaseCredentials {

  private DatabaseCredentials() {
  }

  public static ManagedSecret managedSecret(String path, HikariDataSource dataSource) {
    return ManagedSecret.rotating(path, secrets ->
        secrets.as(UsernamePassword::from).applyTo((username, password) -> {
          HikariConfigMXBean config = dataSource.getHikariConfigMXBean();
          config.setUsername(username);
          config.setPassword(password.toString());

          HikariPoolMXBean pool = dataSource.getHikariPoolMXBean();
          if (pool != null) {
            pool.softEvictConnections();
          }
        }));
  }
}
