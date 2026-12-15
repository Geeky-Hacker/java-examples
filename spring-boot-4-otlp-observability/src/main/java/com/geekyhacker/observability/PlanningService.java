package com.geekyhacker.observability;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;

import java.util.Set;

public class PlanningService {

    private static final CalculationConvention CONVENTION = new CalculationConvention();
    private static final Set<String> KNOWN_TYPES = Set.of("basic", "weighted", "monte-carlo");

    private final ObservationRegistry observations;

    public PlanningService(ObservationRegistry observations) {
        this.observations = observations;
    }

    public int calculate(String type, String requestId, int input) {
        String bounded = KNOWN_TYPES.contains(type) ? type : "other";
        return Observation
                .createNotStarted(null, CONVENTION,
                        () -> new CalculationContext(bounded, requestId), observations)
                .observe(() -> input * 2);
    }

    /** Records an observation with the raw type, bypassing normalization (used to test the MeterFilter). */
    int calculateUnbounded(String rawType, String requestId, int input) {
        return Observation
                .createNotStarted(null, CONVENTION,
                        () -> new CalculationContext(rawType, requestId), observations)
                .observe(() -> input * 2);
    }
}
