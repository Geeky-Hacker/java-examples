package com.geekyhacker.langchain4j;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.tool.ToolExecutionErrorHandler;
import dev.langchain4j.service.tool.policy.ToolCallApprover;
import dev.langchain4j.service.tool.policy.ToolCallApproverDecision;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ToolSafetyTest {

    private Ledger ledger;

    @BeforeEach
    void setUp() {
        ledger = new Ledger();
        ledger.open("Alice", 100);
        ledger.open("Bob", 0);
    }

    private static ToolExecutionRequest call(String id, String name, String arguments) {
        return ToolExecutionRequest.builder().id(id).name(name).arguments(arguments).build();
    }

    private ApprovalAssistant paymentAssistant(ScriptedChatModel model, PaymentTools payments, ToolCallApprover approver) {
        return AiServices.builder(ApprovalAssistant.class)
                .chatModel(model)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(20))
                .tools(payments)
                .toolCallApprover(approver)
                .build();
    }

    private static String lastToolResult(ScriptedChatModel model) {
        List<ChatMessage> messages = model.requests().get(1).messages();
        ChatMessage last = messages.get(messages.size() - 1);
        return ((ToolExecutionResultMessage) last).text();
    }

    @Test
    void smallTransferIsApprovedAndExecuted() {
        PaymentTools payments = new PaymentTools();
        ScriptedChatModel model = new ScriptedChatModel(
                AiMessage.from(List.of(call("1", "transfer", "{\"payee\":\"Bob\",\"amount\":50}"))),
                AiMessage.from("Done"));

        String answer = paymentAssistant(model, payments, TransferLimitApprover.create())
                .chat("Send 50 EUR to Bob").content();

        assertEquals("Done", answer);
        assertEquals(List.of("Bob:50.0"), payments.sent());
    }

    @Test
    void largeTransferIsRejectedByTheApprover() {
        PaymentTools payments = new PaymentTools();
        ScriptedChatModel model = new ScriptedChatModel(
                AiMessage.from(List.of(call("1", "transfer", "{\"payee\":\"Bob\",\"amount\":500}"))),
                AiMessage.from("I could not send it"));

        paymentAssistant(model, payments, TransferLimitApprover.create()).chat("Send 500 EUR to Bob");

        assertTrue(payments.sent().isEmpty());
        assertTrue(lastToolResult(model).contains("manual review"));
    }

    @Test
    void escalatedTransferSuspendsAndResumesAfterRejection() {
        PaymentTools payments = new PaymentTools();
        ScriptedChatModel model = new ScriptedChatModel(
                AiMessage.from(List.of(call("1", "transfer", "{\"payee\":\"Bob\",\"amount\":500}"))),
                AiMessage.from("Understood, nothing was sent"));
        ApprovalAssistant assistant = paymentAssistant(model, payments,
                ToolCallApprover.forEachToolCall((call, request) -> ToolCallApproverDecision.escalate("Large transfer")));

        Result<String> suspended = assistant.chat("Send 500 EUR to Bob");

        assertNotNull(suspended.toolApprovalRequest());
        assertTrue(payments.sent().isEmpty());

        Result<String> resumed = assistant.resume(suspended.toolApprovalRequest().rejectAll("The user said no."));

        assertEquals("Understood, nothing was sent", resumed.content());
        assertTrue(payments.sent().isEmpty());
    }

    @Test
    void guardrailBlocksNonPositiveAmount() {
        ScriptedChatModel model = new ScriptedChatModel(
                AiMessage.from(List.of(call("1", "withdraw", "{\"account\":\"Alice\",\"amount\":-5}"))),
                AiMessage.from("Understood"));
        BankAssistant assistant = AiServices.builder(BankAssistant.class)
                .chatModel(model)
                .tools(new LedgerTools(ledger))
                .toolInputGuardrails(new PositiveAmountGuardrail())
                .build();

        assistant.chat("Withdraw -5 from Alice");

        assertEquals(100, ledger.balance("Alice"));
        assertTrue(lastToolResult(model).contains("greater than zero"));
    }

    @Test
    void failedDepositRollsBackTheWithdrawal() {
        ledger.close("Bob");
        ScriptedChatModel model = new ScriptedChatModel(
                AiMessage.from(List.of(
                        call("1", "withdraw", "{\"account\":\"Alice\",\"amount\":40}"),
                        call("2", "deposit", "{\"account\":\"Bob\",\"amount\":40}"))));
        BankAssistant assistant = AiServices.builder(BankAssistant.class)
                .chatModel(model)
                .tools(new LedgerTools(ledger))
                .compensateOnToolErrors(true)
                .toolExecutionErrorHandler(ToolExecutionErrorHandler.failInvocation())
                .build();

        assertThrows(RuntimeException.class, () -> assistant.chat("Move 40 EUR from Alice to Bob"));

        assertEquals(100, ledger.balance("Alice"));
    }
}
