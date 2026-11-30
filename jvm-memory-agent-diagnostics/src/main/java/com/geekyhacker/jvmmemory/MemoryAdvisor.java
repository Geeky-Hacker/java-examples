package com.geekyhacker.jvmmemory;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;

import java.nio.file.Path;

public interface MemoryAdvisor {

    @SystemMessage("""
            You are a JVM memory troubleshooting assistant. Always call the available tools
            before answering. Base your diagnosis only on their output, say which data is
            missing, and finish with one concrete next step.
            """)
    String diagnose(String question);

    static MemoryAdvisor create(ChatModel model, Path directory) {
        return AiServices.builder(MemoryAdvisor.class)
                .chatModel(model)
                .tools(new DiagnosticsTools(directory))
                .build();
    }
}
