package com.geekyhacker.langchain4j;

import dev.langchain4j.service.Result;
import dev.langchain4j.service.tool.policy.ToolApprovalResponse;

public interface ApprovalAssistant {

    Result<String> chat(String message);

    /** Resumes an invocation that was suspended while waiting for a tool call approval. */
    Result<String> resume(ToolApprovalResponse response);
}
