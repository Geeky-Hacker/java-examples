package com.geekyhacker.observability;

import io.micrometer.core.instrument.Clock;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import io.micrometer.registry.otlp.OtlpConfig;
import io.micrometer.registry.otlp.OtlpMeterRegistry;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlanningObservabilityTest {

    private static Set<String> typeValues(SimpleMeterRegistry meters) {
        return meters.find(CalculationConvention.NAME).timers().stream()
                .map(timer -> timer.getId().getTag(CalculationConvention.TYPE_KEY))
                .collect(Collectors.toSet());
    }

    @Test
    void normalizationBoundsTheTypeTag() {
        SimpleMeterRegistry meters = new SimpleMeterRegistry();
        PlanningService service = new PlanningService(ObservabilitySetup.observationRegistry(meters));

        for (int i = 0; i < 50; i++) {
            service.calculate("client-supplied-" + i, UUID.randomUUID().toString(), i);
        }
        service.calculate("basic", UUID.randomUUID().toString(), 1);

        assertEquals(Set.of("other", "basic"), typeValues(meters));
    }

    @Test
    void meterFilterIsASafetyNetWhenNormalizationIsMissing() {
        SimpleMeterRegistry meters = new SimpleMeterRegistry();
        PlanningService service = new PlanningService(ObservabilitySetup.observationRegistry(meters));

        for (int i = 0; i < 20; i++) {
            service.calculateUnbounded("raw-" + i, UUID.randomUUID().toString(), i);
        }

        assertTrue(typeValues(meters).size() <= ObservabilitySetup.MAX_TYPE_VALUES);
    }

    @Test
    void requestIdIsNotAMetricTag() {
        SimpleMeterRegistry meters = new SimpleMeterRegistry();
        PlanningService service = new PlanningService(ObservabilitySetup.observationRegistry(meters));

        assertEquals(42, service.calculate("basic", UUID.randomUUID().toString(), 21));

        Timer timer = meters.find(CalculationConvention.NAME).timer();
        assertEquals(1, timer.count());
        assertNull(timer.getId().getTag(CalculationConvention.REQUEST_ID_KEY));
    }

    @Test
    void otlpPayloadHasMetricAndTagButNoRequestId() throws Exception {
        String requestId = UUID.randomUUID().toString();
        try (OtlpCapture capture = new OtlpCapture()) {
            OtlpConfig config = key -> switch (key) {
                case "otlp.url" -> capture.metricsUrl();
                case "otlp.step" -> "PT1S";
                default -> null;
            };
            OtlpMeterRegistry meters = new OtlpMeterRegistry(config, Clock.SYSTEM);
            try {
                PlanningService service =
                        new PlanningService(ObservabilitySetup.observationRegistry(meters));

                service.calculate("basic", requestId, 21);

                String body = capture.awaitBodyContaining(CalculationConvention.NAME, Duration.ofSeconds(20));

                assertTrue(body.contains(CalculationConvention.TYPE_KEY));
                assertFalse(body.contains(requestId));
            } finally {
                meters.close();
            }
        }
    }
}
