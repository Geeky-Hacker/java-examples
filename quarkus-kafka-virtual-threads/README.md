# Quarkus Kafka virtual threads

A Quarkus module with a Kafka producer and a blocking consumer annotated with `@RunOnVirtualThread`, using MicroProfile Reactive Messaging.
Tests use the SmallRye in-memory connector, so no Docker or broker is needed: run `mvn verify`. For dev mode (`mvn quarkus:dev`) Docker is needed for Kafka Dev Services.

# Related articles

- [Quarkus Kafka virtual threads: consuming with @RunOnVirtualThread](https://www.geekyhacker.com/quarkus-kafka-virtual-threads/)
