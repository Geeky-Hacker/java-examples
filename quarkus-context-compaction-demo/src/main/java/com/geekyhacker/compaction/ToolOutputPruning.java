package com.geekyhacker.compaction;

import java.util.ArrayList;
import java.util.List;

/** Replaces tool outputs of old turns with a short stub. */
public class ToolOutputPruning implements CompactionStrategy {

    private final int keepLastTurns;

    public ToolOutputPruning(int keepLastTurns) {
        this.keepLastTurns = keepLastTurns;
    }

    @Override
    public List<Message> compact(List<Message> history, int budget) {
        if (Turns.tokens(history) <= budget) {
            return history;
        }
        List<List<Message>> turns = Turns.split(history);
        List<List<Message>> result = new ArrayList<>();
        for (int i = 0; i < turns.size(); i++) {
            boolean old = i < turns.size() - keepLastTurns;
            List<Message> turn = new ArrayList<>();
            for (Message message : turns.get(i)) {
                turn.add(old && message.role() == Message.Role.TOOL_RESULT ? stub(message) : message);
            }
            result.add(turn);
        }
        return Turns.flatten(result);
    }

    private static Message stub(Message message) {
        String text = message.text();
        String preview = text.substring(0, Math.min(40, text.length()));
        return new Message(Message.Role.TOOL_RESULT,
                "[tool output pruned: " + text.length() + " chars, preview: " + preview + "]");
    }
}
