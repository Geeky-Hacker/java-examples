# UUID primary key benchmark

Inserts rows with four Hibernate id strategies (sequence, random UUID, UUIDv7, ULID) into PostgreSQL and reports insert time, index size, leaf density and physical correlation.
Run `mvn verify` (JDK 21+ and Docker are required). The test prints a result table.

# Related articles

- [UUIDv7 primary keys in Hibernate: sequences vs ULID benchmark](https://www.geekyhacker.com/uuidv7-primary-keys-hibernate-postgresql/)
