package com.geekyhacker.langchain4j;

import dev.langchain4j.agent.tool.CompensateFor;
import dev.langchain4j.agent.tool.Tool;

public class LedgerTools {

    private final Ledger ledger;

    public LedgerTools(Ledger ledger) {
        this.ledger = ledger;
    }

    @Tool(description = "Withdraws money from an account")
    public String withdraw(String account, double amount) {
        ledger.withdraw(account, amount);
        return "withdrawn";
    }

    @Tool(description = "Deposits money into an account")
    public String deposit(String account, double amount) {
        ledger.deposit(account, amount);
        return "deposited";
    }

    @CompensateFor("withdraw")
    public void refundWithdrawal(String account, double amount) {
        ledger.deposit(account, amount);
    }
}
