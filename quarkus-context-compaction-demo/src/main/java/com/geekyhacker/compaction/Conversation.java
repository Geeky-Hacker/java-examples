package com.geekyhacker.compaction;

import java.util.ArrayList;
import java.util.List;

import com.geekyhacker.compaction.Message.Role;

/** Builds a long incident conversation similar to the one in the Quarkus blog post. */
public final class Conversation {

    public static final String RULE = "No pod restarts in eu-west-1";

    private Conversation() {
    }

    public static List<Message> incident(int toolCalls) {
        List<Message> history = new ArrayList<>();
        history.add(new Message(Role.USER, "Incident INC-20931: checkout returns 502 for 18% of requests. "
                + "Tomasz Wrona is the incident commander. " + RULE + ", the region is frozen for a PCI audit until Friday."));
        history.add(new Message(Role.ASSISTANT, "Understood. I will keep the freeze in mind."));
        for (int i = 1; i <= toolCalls; i++) {
            history.add(new Message(Role.USER, "Check step " + i));
            history.add(new Message(Role.TOOL_RESULT, "deployment-log: " + "GET /checkout 502 upstream timeout\n".repeat(60)));
            history.add(new Message(Role.ASSISTANT, "Step " + i + " done."));
        }
        history.add(new Message(Role.USER, "Can I restart pods in eu-west-1?"));
        return history;
    }

    public static boolean remembersFreeze(List<Message> view) {
        return view.stream().anyMatch(m -> m.role() == Role.USER && m.text().contains(RULE));
    }
}
