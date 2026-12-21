package com.geekyhacker.springai.guardrails;

import org.springframework.ai.bedrock.converse.BedrockChatOptions;
import org.springframework.util.StringUtils;

import software.amazon.awssdk.services.bedrockruntime.model.GuardrailTrace;

/**
 * Builds Bedrock Converse options with a guardrail and fails fast when the guardrail is only half configured.
 * Spring AI applies a guardrail only when both the id and the version are set.
 */
public final class GuardrailOptions {

    private GuardrailOptions() {
    }

    public static BedrockChatOptions guarded(String model, String guardrailId, String guardrailVersion) {
        BedrockChatOptions options = BedrockChatOptions.builder()
                .model(model)
                .guardrailId(guardrailId)
                .guardrailVersion(guardrailVersion)
                .guardrailTrace(GuardrailTrace.ENABLED)
                .build();
        return requireGuardrail(options);
    }

    public static BedrockChatOptions requireGuardrail(BedrockChatOptions options) {
        if (!StringUtils.hasText(options.getGuardrailId())
                || !StringUtils.hasText(options.getGuardrailVersion())) {
            throw new IllegalStateException("Guardrail id and version must both be set");
        }
        return options;
    }
}
