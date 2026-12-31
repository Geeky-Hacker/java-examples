package com.geekyhacker.claude;

import java.util.Arrays;
import java.util.List;

public class EffortComparison {

    private static final String TASK = """
            Write a thread-safe LRU cache in Java 21 with get and put in O(1).
            Return only the code.
            """;

    public static void main(String[] args) {
        String apiKey = System.getenv("ANTHROPIC_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.err.println("Set ANTHROPIC_API_KEY first.");
            System.exit(1);
        }
        boolean langChain4j = args.length > 0 && args[0].equals("langchain4j");
        ClaudeClient client = langChain4j
                ? new LangChain4jClaudeClient(null, apiKey)
                : new SpringAiClaudeClient(null, apiKey);
        List<String> efforts = args.length > 1
                ? Arrays.asList(args).subList(1, args.length)
                : List.of("low", "medium", "high");

        System.out.printf("%-18s %-7s %8s %8s %9s %10s %s%n",
                "model", "effort", "input", "output", "seconds", "cost USD", "stop");
        for (String model : List.of("claude-sonnet-5-6", "claude-opus-5-6")) {
            for (String effort : efforts) {
                RunResult result = client.run(model, effort, TASK);
                System.out.printf("%-18s %-7s %8d %8d %9.1f %10.4f %s%n",
                        model, effort, result.inputTokens(), result.outputTokens(),
                        result.latency().toMillis() / 1000.0, result.costUsd(), result.stopReason());
            }
        }
    }
}
