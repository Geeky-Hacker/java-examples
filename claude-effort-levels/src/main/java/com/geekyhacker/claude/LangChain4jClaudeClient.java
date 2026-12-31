package com.geekyhacker.claude;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.anthropic.AnthropicChatModel;
import dev.langchain4j.model.anthropic.AnthropicChatResponseMetadata;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.output.TokenUsage;

public class LangChain4jClaudeClient implements ClaudeClient {

    private final ObjectMapper json = new ObjectMapper();
    private final String baseUrl;
    private final String apiKey;

    /** Pass a null base URL to use the Claude API. */
    public LangChain4jClaudeClient(String baseUrl, String apiKey) {
        this.baseUrl = baseUrl == null ? null : baseUrl + "/v1/";
        this.apiKey = apiKey;
    }

    @Override
    public RunResult run(String model, String effort, String task) {
        ChatModel chatModel = AnthropicChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(model)
                .maxTokens(16_000)
                .customParameters(Map.of("output_config", Map.of("effort", effort)))
                .timeout(Duration.ofMinutes(10))
                .build();

        long start = System.nanoTime();
        ChatResponse response = chatModel.chat(UserMessage.from(task));
        Duration latency = Duration.ofNanos(System.nanoTime() - start);

        TokenUsage usage = response.tokenUsage();
        return new RunResult(model, effort, usage.inputTokenCount(), usage.outputTokenCount(), latency,
                stopReason(response), Objects.toString(response.aiMessage().text(), ""));
    }

    private String stopReason(ChatResponse response) {
        AnthropicChatResponseMetadata metadata = (AnthropicChatResponseMetadata) response.metadata();
        try {
            return json.readTree(metadata.rawHttpResponse().body()).path("stop_reason").asText();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
