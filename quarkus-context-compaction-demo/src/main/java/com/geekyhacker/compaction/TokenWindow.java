package com.geekyhacker.compaction;

import java.util.ArrayList;
import java.util.List;

/** Keeps the most recent whole turns that fit the token budget. The latest turn is always kept. */
public record TokenWindow(int budget) implements CompactionStrategy {

    @Override
    public List<Message> compact(List<Message> history) {
        List<List<Message>> turns = CompactionStrategy.turns(history);
        List<List<Message>> kept = new ArrayList<>();
        int used = 0;
        for (int i = turns.size() - 1; i >= 0; i--) {
            int cost = TokenEstimator.estimate(turns.get(i));
            if (!kept.isEmpty() && used + cost > budget) {
                break;
            }
            kept.add(0, turns.get(i));
            used += cost;
        }
        return kept.stream().flatMap(List::stream).toList();
    }
}
