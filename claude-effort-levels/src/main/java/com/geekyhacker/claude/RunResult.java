package com.geekyhacker.claude;

import java.time.Duration;

public record RunResult(String model, String effort, long inputTokens, long outputTokens,
                        Duration latency, String stopReason, String text) {

    public double costUsd() {
        return Pricing.costUsd(model, inputTokens, outputTokens);
    }
}
