package com.geekyhacker.springai.session;

import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

/**
 * A fake model that records every prompt and answers "Reply N".
 */
class RecordingChatModel implements ChatModel {

    private final List<Prompt> prompts = new ArrayList<>();

    @Override
    public ChatResponse call(Prompt prompt) {
        prompts.add(prompt);
        return new ChatResponse(List.of(new Generation(new AssistantMessage("Reply " + prompts.size()))));
    }

    List<Prompt> prompts() {
        return prompts;
    }

    List<Message> lastPromptMessages() {
        return prompts.get(prompts.size() - 1).getInstructions();
    }

    boolean lastPromptContains(String text) {
        return lastPromptMessages().stream()
                .anyMatch(m -> m.getText() != null && m.getText().contains(text));
    }
}
