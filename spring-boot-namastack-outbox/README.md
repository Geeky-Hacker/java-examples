# Spring Boot transactional outbox with Namastack Outbox 2.0

Shows an order and its event committed in one transaction, then processed in order by outbox handlers (shipment prepared, shipment cancelled). Uses H2 in-memory, so no Docker is needed.

Run the tests with `mvn verify` (JDK 21 or newer).

# Related articles

- [Transactional outbox with Spring Boot and Namastack Outbox 2.0](https://www.geekyhacker.com/transactional-outbox-spring-boot-namastack/)
