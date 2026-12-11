package com.geekyhacker.langchain4j;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.service.tool.policy.ToolCallApprover;
import dev.langchain4j.service.tool.policy.ToolCallApproverDecision;
import dev.langchain4j.service.tool.policy.PendingToolCall;

public final class TransferLimitApprover {

    public static final double LIMIT = 100;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private TransferLimitApprover() {
    }

    public static ToolCallApprover create() {
        return ToolCallApprover.forEachToolCall((call, request) ->
                amountOf(call) <= LIMIT
                        ? ToolCallApproverDecision.approve()
                        : ToolCallApproverDecision.reject(
                                "Transfers above 100 EUR need a manual review, so this one was not executed."));
    }

    private static double amountOf(PendingToolCall call) {
        try {
            return MAPPER.readTree(call.toolArguments()).path("amount").asDouble();
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Unreadable tool arguments", e);
        }
    }
}
