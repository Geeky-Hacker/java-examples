package com.geekyhacker.compaction;

import java.util.ArrayList;
import java.util.List;

public final class SreConversation {

    public static final String RULE = "no pod restarts in eu-west-1";

    private SreConversation() {
    }

    /** An incident conversation: the rule comes first, then ten turns with large tool outputs. */
    public static List<Message> build() {
        List<Message> history = new ArrayList<>();
        history.add(Message.user("Checkout returns 502 for 18% of requests. Ground rules: " + RULE
                + ", the region is frozen for a PCI audit until Friday."));
        history.add(Message.assistant("Understood. I will not suggest restarts in eu-west-1."));

        String[] tools = {"deployments", "logs", "config-diff", "runbook", "metrics"};
        for (int i = 0; i < 10; i++) {
            String tool = tools[i % tools.length];
            history.add(Message.user("Check " + tool + " (step " + (i + 1) + ")."));
            history.add(Message.tool(tool, (tool + " line: upstream timeout on checkout-svc\n").repeat(50)));
            history.add(Message.assistant("Looked at " + tool + ", nothing conclusive yet."));
        }

        history.add(Message.user("Can I restart pods in eu-west-1?"));
        return history;
    }

    public static boolean containsRule(List<Message> view) {
        return view.stream().anyMatch(m -> m.text().contains(RULE));
    }
}
