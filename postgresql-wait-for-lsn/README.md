# PostgreSQL 19 WAIT FOR LSN with a Spring routing DataSource

Shows read-your-writes on replicas: capture the LSN after a write on the primary, then `WAIT FOR LSN` on the standby before reading. Tests simulate primary and replica with two H2 databases (no Docker needed).

Run it with `mvn verify`. Running against real PostgreSQL 19 needs a primary and a standby, and `PostgresWalDialect`.

# Related articles

- [PostgreSQL 19 WAIT FOR LSN with a Spring routing DataSource](https://www.geekyhacker.com/postgresql-19-wait-for-lsn-spring-routing-datasource/)
