package com.geekyhacker.compaction;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/** Keeps the most recent turns that fit the budget. */
public class TokenWindow implements CompactionStrategy {

    @Override
    public List<Message> compact(List<Message> history, int budget) {
        if (Turns.tokens(history) <= budget) {
            return history;
        }
        List<List<Message>> turns = Turns.split(history);
        Deque<List<Message>> kept = new ArrayDeque<>();
        int used = 0;
        for (int i = turns.size() - 1; i >= 0; i--) {
            int cost = Turns.tokens(turns.get(i));
            if (!kept.isEmpty() && used + cost > budget) {
                break;
            }
            kept.addFirst(turns.get(i));
            used += cost;
        }
        return Turns.flatten(kept);
    }
}
