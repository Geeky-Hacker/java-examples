package com.geekyhacker.springai.session;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionEvent;
import org.springframework.ai.session.SessionService;

import static org.assertj.core.api.Assertions.assertThat;

class SessionMigrationTest {

    private RecordingChatModel model;
    private SessionService sessionService;

    @BeforeEach
    void setUp() {
        model = new RecordingChatModel();
        sessionService = DefaultSessionService.builder()
                .sessionRepository(InMemorySessionRepository.builder().build())
                .build();
    }

    @Test
    void secondCallSeesTheFirstTurn() {
        AssistantService service = new AssistantService(model, sessionService, 20, 10);

        service.chat("s1", "My name is Alice");
        service.chat("s1", "What is my name?");

        assertThat(model.lastPromptContains("My name is Alice")).isTrue();
        assertThat(model.lastPromptContains("Reply 1")).isTrue();
    }

    @Test
    void sessionsAreIsolated() {
        AssistantService service = new AssistantService(model, sessionService, 20, 10);

        service.chat("s1", "My name is Alice");
        service.chat("s2", "Who am I?");

        assertThat(model.lastPromptContains("Alice")).isFalse();
    }

    @Test
    void callWithoutSessionIdFails() {
        AssistantService service = new AssistantService(model, sessionService, 20, 10);

        Throwable thrown = null;
        try {
            service.chatWithoutSession("Hello");
        } catch (Throwable t) {
            thrown = t;
        }

        assertThat(thrown).isNotNull();
        boolean found = false;
        for (Throwable t = thrown; t != null; t = t.getCause()) {
            if (t instanceof IllegalStateException) {
                found = true;
                break;
            }
        }
        assertThat(found).isTrue();
    }

    @Test
    void systemPromptIsSentButNotStored() {
        AssistantService service = new AssistantService(model, sessionService, 20, 10);

        service.chat("s1", "Hello");

        assertThat(model.lastPromptMessages())
                .anyMatch(m -> m.getMessageType() == MessageType.SYSTEM);
        assertThat(sessionService.getMessages("s1"))
                .noneMatch(m -> m.getMessageType() == MessageType.SYSTEM);
    }

    @Test
    void compactionChangesTheViewNotTheLog() {
        AssistantService service = new AssistantService(model, sessionService, 2, 1);

        service.chat("s1", "first question");
        service.chat("s1", "second question");
        service.chat("s1", "third question");

        List<Message> active = sessionService.getActiveMessages("s1");
        List<SessionEvent> log = sessionService.getEvents("s1", EventFilter.all());

        assertThat(log).hasSizeGreaterThanOrEqualTo(6);
        assertThat(active.size()).isLessThan(log.size());

        service.chat("s1", "fourth question");

        assertThat(model.lastPromptContains("first question")).isFalse();
        assertThat(model.lastPromptContains("third question")).isTrue();
    }

    @Test
    @SuppressWarnings({"removal", "deprecation"})
    void oldConversationIsCopiedIntoASession() {
        ChatMemory chatMemory = MessageWindowChatMemory.builder().build();
        chatMemory.add("legacy", List.of(
                new SystemMessage("old system prompt"),
                new UserMessage("My favourite language is Java"),
                new AssistantMessage("Noted")));

        ChatMemoryMigrator migrator = new ChatMemoryMigrator();
        int copied = migrator.migrate(chatMemory, sessionService, "legacy");
        int copiedAgain = migrator.migrate(chatMemory, sessionService, "legacy");

        assertThat(copied).isEqualTo(2);
        assertThat(copiedAgain).isZero();

        AssistantService service = new AssistantService(model, sessionService, 20, 10);
        service.chat("legacy", "What is my favourite language?");

        assertThat(model.lastPromptContains("My favourite language is Java")).isTrue();
    }
}
