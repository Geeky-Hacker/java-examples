package com.geekyhacker.kafka.share;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class JobWorker {

    public static final String TOPIC = "jobs";
    public static final String GROUP = "job-workers";

    private final Map<String, String> processedBy = new ConcurrentHashMap<>();

    @KafkaListener(topics = TOPIC, groupId = GROUP,
            containerFactory = "shareKafkaListenerContainerFactory")
    public void work(ConsumerRecord<String, String> record) throws InterruptedException {
        Thread.sleep(100); // simulated workload
        processedBy.put(record.value(), Thread.currentThread().getName());
    }

    public Map<String, String> processedBy() {
        return processedBy;
    }
}
