package com.geekyhacker.observability;

import io.micrometer.common.KeyValues;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationConvention;

public class CalculationConvention implements ObservationConvention<CalculationContext> {

    public static final String NAME = "planning.calculate";
    public static final String TYPE_KEY = "calculation.type";
    public static final String REQUEST_ID_KEY = "request.id";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public KeyValues getLowCardinalityKeyValues(CalculationContext context) {
        return KeyValues.of(TYPE_KEY, context.type());
    }

    @Override
    public KeyValues getHighCardinalityKeyValues(CalculationContext context) {
        return KeyValues.of(REQUEST_ID_KEY, context.requestId());
    }

    @Override
    public boolean supportsContext(Observation.Context context) {
        return context instanceof CalculationContext;
    }
}
