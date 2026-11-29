package com.geekyhacker.jvmmemory;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;

import java.util.List;

/**
 * Behaves like a model: first asks for all tools, then answers from the tool results.
 */
class FakeChatModel implements ChatModel {

    @Override
    public ChatResponse doChat(ChatRequest request) {
        List<String> toolResults = request.messages().stream()
                .filter(ToolExecutionResultMessage.class::isInstance)
                .map(m -> ((ToolExecutionResultMessage) m).text())
                .toList();
        if (toolResults.isEmpty()) {
            return ChatResponse.builder()
                    .aiMessage(AiMessage.builder()
                            .toolExecutionRequests(List.of(
                                    call("1", "gcSummary"),
                                    call("2", "nativeMemorySummary"),
                                    call("3", "heapHistogram")))
                            .build())
                    .build();
        }
        return ChatResponse.builder()
                .aiMessage(AiMessage.from("Diagnosis based on: " + String.join(" | ", toolResults)))
                .build();
    }

    private static ToolExecutionRequest call(String id, String name) {
        return ToolExecutionRequest.builder().id(id).name(name).arguments("{}").build();
    }
}
