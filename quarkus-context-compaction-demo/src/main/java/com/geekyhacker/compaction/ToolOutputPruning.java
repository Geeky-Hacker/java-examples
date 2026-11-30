package com.geekyhacker.compaction;

import java.util.ArrayList;
import java.util.List;

/** Replaces tool outputs of old turns with a small stub. No message is dropped. */
public record ToolOutputPruning(int keepLastTurns) implements CompactionStrategy {

    @Override
    public List<Message> compact(List<Message> history) {
        List<List<Message>> turns = CompactionStrategy.turns(history);
        int firstKept = Math.max(0, turns.size() - keepLastTurns);
        List<Message> view = new ArrayList<>();
        for (int i = 0; i < turns.size(); i++) {
            for (Message message : turns.get(i)) {
                boolean old = i < firstKept;
                view.add(old && message.role() == Message.Role.TOOL ? stub(message) : message);
            }
        }
        return view;
    }

    private static Message stub(Message message) {
        String text = message.text();
        String preview = text.substring(0, Math.min(40, text.length()));
        return Message.tool(message.toolName(),
                "[pruned tool output: tool=%s, size=%d chars, preview=\"%s\"]"
                        .formatted(message.toolName(), text.length(), preview));
    }
}
