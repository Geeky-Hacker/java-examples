# spring-kafka-share-consumers

Shows Kafka share groups (KIP-932) with Spring for Apache Kafka: five share consumer threads read a single-partition topic, and a Testcontainers test (`apache/kafka:4.4.0`) checks that more than one thread processes the records.
Run it with `mvn verify` (JDK 21+ and Docker are required).

# Related articles

- [Kafka share consumers in Spring Boot without extra partitions](https://www.geekyhacker.com/kafka-share-consumers-spring-boot/)
