package com.geekyhacker.langchain4j;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A minimal in-memory ledger. It deliberately does not validate the sign of the amount,
 * so the input guardrail is what protects it.
 */
public class Ledger {

    private final Map<String, Double> balances = new ConcurrentHashMap<>();
    private final Set<String> closed = ConcurrentHashMap.newKeySet();

    public void open(String account, double initialBalance) {
        balances.put(account, initialBalance);
    }

    public void close(String account) {
        closed.add(account);
    }

    public double balance(String account) {
        return balances.getOrDefault(account, 0.0);
    }

    public void withdraw(String account, double amount) {
        balances.merge(account, -amount, Double::sum);
    }

    public void deposit(String account, double amount) {
        if (closed.contains(account)) {
            throw new IllegalStateException("Account " + account + " is closed");
        }
        balances.merge(account, amount, Double::sum);
    }
}
