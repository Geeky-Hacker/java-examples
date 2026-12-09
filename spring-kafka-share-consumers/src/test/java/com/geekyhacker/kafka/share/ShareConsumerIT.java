package com.geekyhacker.kafka.share;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.AlterConfigOp;
import org.apache.kafka.clients.admin.ConfigEntry;
import org.apache.kafka.clients.admin.FeatureUpdate;
import org.apache.kafka.clients.admin.FinalizedVersionRange;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.admin.UpdateFeaturesOptions;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.config.ConfigResource;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.kafka.KafkaContainer;

@SpringBootTest
class ShareConsumerIT {

    private static final int JOBS = 60;

    private static final KafkaContainer KAFKA = new KafkaContainer("apache/kafka:4.4.0")
            // single broker: the share coordinator state topic must not require 3 replicas
            .withEnv("KAFKA_SHARE_COORDINATOR_STATE_TOPIC_REPLICATION_FACTOR", "1")
            .withEnv("KAFKA_SHARE_COORDINATOR_STATE_TOPIC_MIN_ISR", "1");

    static {
        KAFKA.start();
        try (Admin admin = Admin.create(Map.of("bootstrap.servers", KAFKA.getBootstrapServers()))) {
            // one partition on purpose: parallelism must come from the share group
            admin.createTopics(List.of(new NewTopic(JobWorker.TOPIC, 1, (short) 1))).all().get();
            enableShareGroups(admin);
        } catch (Exception e) {
            throw new IllegalStateException("Could not prepare the Kafka broker", e);
        }
    }

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
    }

    @Autowired
    private JobWorker worker;

    @Test
    void manyConsumersShareOnePartition() {
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(Map.of(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers(),
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class,
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class))) {
            for (int i = 0; i < JOBS; i++) {
                producer.send(new ProducerRecord<>(JobWorker.TOPIC, "job-" + i));
            }
            producer.flush();
        }

        await().atMost(Duration.ofSeconds(90))
                .untilAsserted(() -> assertThat(worker.processedBy()).hasSize(JOBS));

        assertThat(new HashSet<>(worker.processedBy().values()).size()).isGreaterThan(1);
    }

    private static void enableShareGroups(Admin admin) throws Exception {
        FinalizedVersionRange current = admin.describeFeatures().featureMetadata().get()
                .finalizedFeatures().get("share.version");
        if (current == null || current.maxVersionLevel() < 1) {
            admin.updateFeatures(
                    Map.of("share.version",
                            new FeatureUpdate((short) 1, FeatureUpdate.UpgradeType.UPGRADE)),
                    new UpdateFeaturesOptions()).all().get();
        }
        ConfigResource group = new ConfigResource(ConfigResource.Type.GROUP, JobWorker.GROUP);
        admin.incrementalAlterConfigs(Map.of(group, List.of(new AlterConfigOp(
                new ConfigEntry("share.auto.offset.reset", "earliest"),
                AlterConfigOp.OpType.SET)))).all().get();
    }
}
