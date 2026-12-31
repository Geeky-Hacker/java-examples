package com.geekyhacker.claude;

/** Base prices in USD per million tokens, without prompt caching or batch discounts. */
public final class Pricing {

    private Pricing() {
    }

    public static double costUsd(String model, long inputTokens, long outputTokens) {
        return switch (model) {
            case "claude-opus-5-6" -> cost(inputTokens, 4, outputTokens, 20);
            case "claude-sonnet-5-6" -> cost(inputTokens, 2, outputTokens, 10);
            default -> throw new IllegalArgumentException("No price for model " + model);
        };
    }

    private static double cost(long inputTokens, double inputPrice, long outputTokens, double outputPrice) {
        return (inputTokens * inputPrice + outputTokens * outputPrice) / 1_000_000.0;
    }
}
