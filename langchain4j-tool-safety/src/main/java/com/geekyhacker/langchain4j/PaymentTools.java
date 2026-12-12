package com.geekyhacker.langchain4j;

import dev.langchain4j.agent.tool.Tool;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class PaymentTools {

    private final List<String> sent = new CopyOnWriteArrayList<>();

    @Tool(description = "Transfers money to a payee in EUR", requiresApproval = true)
    public String transfer(String payee, double amount) {
        sent.add(payee + ":" + amount);
        return "Transferred " + amount + " EUR to " + payee;
    }

    public List<String> sent() {
        return sent;
    }
}
