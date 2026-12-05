package com.geekyhacker.springai.session;

import java.util.List;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.SessionService;

/**
 * Copies a conversation from the deprecated ChatMemory into a session.
 */
public class ChatMemoryMigrator {

    /**
     * Copies every non-system message and returns how many were copied.
     * Returns 0 when the session already has messages, so a second run does not duplicate history.
     */
    @SuppressWarnings({"removal", "deprecation"})
    public int migrate(ChatMemory chatMemory, SessionService sessionService, String conversationId) {
        sessionService.findOrCreate(CreateSessionRequest.builder().id(conversationId).build());
        if (!sessionService.getMessages(conversationId).isEmpty()) {
            return 0;
        }
        List<Message> messages = chatMemory.get(conversationId);
        int copied = 0;
        for (Message message : messages) {
            if (message instanceof SystemMessage) {
                continue;
            }
            sessionService.appendMessage(conversationId, message);
            copied++;
        }
        return copied;
    }
}
