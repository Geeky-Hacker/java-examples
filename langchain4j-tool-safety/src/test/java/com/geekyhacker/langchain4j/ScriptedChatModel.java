package com.geekyhacker.langchain4j;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/** A fake model that answers with prepared messages, in order, and records every request. */
class ScriptedChatModel implements ChatModel {

    private final Queue<AiMessage> script = new LinkedList<>();
    private final List<ChatRequest> requests = new ArrayList<>();

    ScriptedChatModel(AiMessage... messages) {
        script.addAll(Arrays.asList(messages));
    }

    @Override
    public ChatResponse doChat(ChatRequest chatRequest) {
        requests.add(chatRequest);
        AiMessage next = script.poll();
        if (next == null) {
            throw new IllegalStateException("The script is exhausted");
        }
        return ChatResponse.builder().aiMessage(next).build();
    }

    List<ChatRequest> requests() {
        return requests;
    }
}
