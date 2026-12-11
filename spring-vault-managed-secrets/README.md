# spring-vault-managed-secrets

Shows how to declare a Spring Vault 4.1 `ManagedSecret` that applies rotating database credentials to a HikariCP pool.
The test simulates a Vault lease event against an in-memory H2 database, so no Vault server or Docker is needed. Run it with `mvn verify`.

# Related articles

- [Spring Vault managed secrets for dynamic database credentials](https://www.geekyhacker.com/spring-vault-managed-secrets-dynamic-credentials/)
