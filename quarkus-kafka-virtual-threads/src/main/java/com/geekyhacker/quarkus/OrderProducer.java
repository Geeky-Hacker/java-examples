package com.geekyhacker.quarkus;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

@ApplicationScoped
public class OrderProducer {

    @Inject
    @Channel("orders-out")
    Emitter<String> emitter;

    public void send(String orderId) {
        emitter.send(orderId);
    }
}
