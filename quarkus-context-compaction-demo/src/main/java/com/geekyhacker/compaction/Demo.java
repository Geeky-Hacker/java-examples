package com.geekyhacker.compaction;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Demo {

    private Demo() {
    }

    public static void main(String[] args) {
        List<Message> history = SreConversation.build();
        Map<String, CompactionStrategy> strategies = new LinkedHashMap<>();
        strategies.put("message-window", new MessageWindow(3));
        strategies.put("token-window", new TokenWindow(1500));
        strategies.put("tool-output-pruning", new ToolOutputPruning(1));

        System.out.printf("%-22s %7s %s%n", "strategy", "tokens", "keeps rule");
        System.out.printf("%-22s %7d %s%n", "full-history", TokenEstimator.estimate(history),
                SreConversation.containsRule(history));
        strategies.forEach((name, strategy) -> {
            List<Message> view = strategy.compact(history);
            System.out.printf("%-22s %7d %s%n", name, TokenEstimator.estimate(view),
                    SreConversation.containsRule(view));
        });
    }
}
