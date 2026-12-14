package com.geekyhacker.observability;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.config.MeterFilter;
import io.micrometer.core.instrument.observation.DefaultMeterObservationHandler;
import io.micrometer.observation.ObservationRegistry;

public final class ObservabilitySetup {

    /** Three known calculation types plus "other". */
    public static final int MAX_TYPE_VALUES = 4;

    private ObservabilitySetup() {
    }

    public static ObservationRegistry observationRegistry(MeterRegistry meters) {
        meters.config().meterFilter(MeterFilter.maximumAllowableTags(
                CalculationConvention.NAME,
                CalculationConvention.TYPE_KEY,
                MAX_TYPE_VALUES,
                MeterFilter.deny()));

        ObservationRegistry observations = ObservationRegistry.create();
        observations.observationConfig()
                .observationHandler(new DefaultMeterObservationHandler(meters));
        return observations;
    }
}
