package com.geekyhacker.quarkus;

import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.smallrye.reactive.messaging.memory.InMemoryConnector;
import io.smallrye.reactive.messaging.memory.InMemorySink;
import io.smallrye.reactive.messaging.memory.InMemorySource;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.spi.Connector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@QuarkusTest
@WithTestResource(InMemoryKafkaResource.class)
class OrderConsumerTest {

    @Inject
    @Connector("smallrye-in-memory")
    InMemoryConnector connector;

    @Inject
    ProcessingLog log;

    @Inject
    OrderProducer producer;

    @BeforeEach
    void reset() {
        log.clear();
        InMemorySink<String> receipts = connector.sink("receipts");
        receipts.clear();
        InMemorySink<String> ordersOut = connector.sink("orders-out");
        ordersOut.clear();
    }

    @Test
    void blockingConsumerRunsOnVirtualThreads() throws InterruptedException {
        InMemorySource<String> orders = connector.source("orders");
        InMemorySink<String> receipts = connector.sink("receipts");

        for (int i = 0; i < 20; i++) {
            orders.send("order-" + i);
        }

        await(() -> log.entries().size() == 20);
        await(() -> receipts.received().size() == 20);

        assertTrue(log.entries().stream().allMatch(ProcessingLog.Entry::virtual));
        assertTrue(log.maxInFlight() > 1, "messages should be processed concurrently");
    }

    @Test
    void producerPublishesToOrdersChannel() throws InterruptedException {
        InMemorySink<String> ordersOut = connector.sink("orders-out");

        producer.send("A-1");

        await(() -> ordersOut.received().size() == 1);
        assertEquals("A-1", ordersOut.received().get(0).getPayload());
    }

    private static void await(BooleanSupplier condition) throws InterruptedException {
        long deadline = System.nanoTime() + Duration.ofSeconds(10).toNanos();
        while (!condition.getAsBoolean()) {
            if (System.nanoTime() > deadline) {
                fail("Condition not met within 10 seconds");
            }
            Thread.sleep(25);
        }
    }
}
