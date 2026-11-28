package com.geekyhacker.quarkus;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import io.smallrye.reactive.messaging.memory.InMemoryConnector;

import java.util.HashMap;
import java.util.Map;

public class InMemoryKafkaResource implements QuarkusTestResourceLifecycleManager {

    @Override
    public Map<String, String> start() {
        Map<String, String> props = new HashMap<>();
        props.putAll(InMemoryConnector.switchIncomingChannelsToInMemory("orders"));
        props.putAll(InMemoryConnector.switchOutgoingChannelsToInMemory("orders-out", "receipts"));
        return props;
    }

    @Override
    public void stop() {
        InMemoryConnector.clear();
    }
}
