package com.geekyhacker.springai.session;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;

/**
 * A small chat service whose memory is the Spring AI 2.1 Session API.
 */
public class AssistantService {

    private final ChatClient chatClient;

    public AssistantService(ChatModel chatModel, SessionService sessionService,
                            int maxTurns, int keepTurns) {
        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem("You are a concise assistant.")
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .compaction(new TurnCountTrigger(maxTurns),
                                WindowCompactionStrategy.builder().lastTurns(keepTurns).build())
                        .build())
                .build();
    }

    public String chat(String sessionId, String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();
    }

    public String chatWithoutSession(String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }
}
