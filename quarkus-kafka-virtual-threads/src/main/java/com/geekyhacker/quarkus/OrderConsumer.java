package com.geekyhacker.quarkus;

import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;

@ApplicationScoped
public class OrderConsumer {

    @Inject
    @Channel("receipts")
    Emitter<String> receipts;

    @Inject
    ProcessingLog log;

    @Incoming("orders")
    @RunOnVirtualThread
    public void process(String orderId) {
        log.started();
        try {
            // Stand-in for a slow blocking call (REST, JDBC, webhook...)
            Thread.sleep(200);
            receipts.send("processed:" + orderId);
            log.record(orderId, Thread.currentThread().isVirtual(),
                    Thread.currentThread().toString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            log.finished();
        }
    }
}
