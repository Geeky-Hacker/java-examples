package com.geekyhacker.compaction;

import java.util.List;

/** Keeps the last N whole turns. */
public record MessageWindow(int maxTurns) implements CompactionStrategy {

    @Override
    public List<Message> compact(List<Message> history) {
        List<List<Message>> turns = CompactionStrategy.turns(history);
        int from = Math.max(0, turns.size() - maxTurns);
        return turns.subList(from, turns.size()).stream().flatMap(List::stream).toList();
    }
}
