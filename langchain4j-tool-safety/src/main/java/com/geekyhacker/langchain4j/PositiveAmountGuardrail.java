package com.geekyhacker.langchain4j;

import dev.langchain4j.guardrail.ToolInputGuardrail;
import dev.langchain4j.guardrail.ToolInputGuardrailRequest;
import dev.langchain4j.guardrail.ToolInputGuardrailResult;

public class PositiveAmountGuardrail implements ToolInputGuardrail {

    @Override
    public ToolInputGuardrailResult validate(ToolInputGuardrailRequest request) {
        Object amount = request.toolArgumentsAsMap().get("amount");
        if (amount instanceof Number number && number.doubleValue() <= 0) {
            return failure("The amount must be greater than zero. Call the tool again with a valid amount.");
        }
        return success();
    }
}
