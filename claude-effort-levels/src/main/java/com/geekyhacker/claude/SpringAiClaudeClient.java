package com.geekyhacker.claude;

import java.time.Duration;
import java.util.Objects;

import com.anthropic.models.messages.OutputConfig;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.anthropic.AnthropicChatOptions;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

public class SpringAiClaudeClient implements ClaudeClient {

    private final AnthropicChatModel chatModel;

    /** Pass null for both arguments to use the SDK defaults and environment variables. */
    public SpringAiClaudeClient(String baseUrl, String apiKey) {
        this.chatModel = AnthropicChatModel.builder()
                .options(AnthropicChatOptions.builder().baseUrl(baseUrl).apiKey(apiKey).build())
                .build();
    }

    @Override
    public RunResult run(String model, String effort, String task) {
        AnthropicChatOptions options = AnthropicChatOptions.builder()
                .model(model)
                .maxTokens(16_000)
                .effort(OutputConfig.Effort.of(effort))
                .timeout(Duration.ofMinutes(10))
                .build();

        long start = System.nanoTime();
        ChatResponse response = chatModel.call(new Prompt(task, options));
        Duration latency = Duration.ofNanos(System.nanoTime() - start);

        Generation generation = response.getResult();
        if (generation == null) {
            // Empty content, for example a refusal before any output. Usage is not available.
            return new RunResult(model, effort, 0, 0, latency, "empty_response", "");
        }
        Usage usage = response.getMetadata().getUsage();
        return new RunResult(model, effort, usage.getPromptTokens(), usage.getCompletionTokens(), latency,
                generation.getMetadata().getFinishReason(),
                Objects.toString(generation.getOutput().getText(), ""));
    }
}
