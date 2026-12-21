package com.geekyhacker.springai.guardrails;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.ai.bedrock.converse.BedrockChatOptions;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;

import software.amazon.awssdk.services.bedrockruntime.model.GuardrailTrace;

class GuardrailOptionsTest {

    @Test
    void guardedOptionsCarryGuardrailSettings() {
        BedrockChatOptions options = GuardrailOptions.guarded("my-model", "gr-abc123", "1");

        assertThat(options.getModel()).isEqualTo("my-model");
        assertThat(options.getGuardrailId()).isEqualTo("gr-abc123");
        assertThat(options.getGuardrailVersion()).isEqualTo("1");
        assertThat(options.getGuardrailTrace()).isEqualTo(GuardrailTrace.ENABLED);
    }

    @Test
    void missingGuardrailVersionIsRejected() {
        assertThatThrownBy(() -> GuardrailOptions.guarded("my-model", "gr-abc123", " "))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("both be set");
    }

    @Test
    void optionsWithoutGuardrailAreRejected() {
        BedrockChatOptions options = BedrockChatOptions.builder().model("my-model").build();

        assertThatThrownBy(() -> GuardrailOptions.requireGuardrail(options))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void exampleYamlDeclaresModernStdioConnectionAndGuardrail() throws IOException {
        List<PropertySource<?>> sources = new YamlPropertySourceLoader()
                .load("mcp-guardrails", new ClassPathResource("mcp-guardrails.yml"));
        PropertySource<?> yaml = sources.get(0);
        String stdio = "spring.ai.mcp.client.stdio.connections.files.";

        assertThat(yaml.getProperty(stdio + "protocol")).isEqualTo("MODERN");
        assertThat(yaml.getProperty(stdio + "client-scope")).isEqualTo("SHARED");
        assertThat(yaml.getProperty(stdio + "listen")).isEqualTo(true);
        assertThat(yaml.getProperty(stdio + "command")).isEqualTo("java");
        assertThat(yaml.getProperty("spring.ai.bedrock.converse.chat.guardrail-id")).isEqualTo("gr-abc123");
        assertThat(yaml.getProperty("spring.ai.bedrock.converse.chat.guardrail-version")).isEqualTo("1");
    }
}
