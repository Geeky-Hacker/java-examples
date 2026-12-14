package com.geekyhacker.observability;

import io.micrometer.observation.Observation;

public class CalculationContext extends Observation.Context {

    private final String type;
    private final String requestId;

    public CalculationContext(String type, String requestId) {
        this.type = type;
        this.requestId = requestId;
    }

    public String type() {
        return type;
    }

    public String requestId() {
        return requestId;
    }
}
