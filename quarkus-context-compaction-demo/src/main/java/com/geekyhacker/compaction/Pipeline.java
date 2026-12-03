package com.geekyhacker.compaction;

import java.util.List;

/** Chains strategies, cheapest first, and stops as soon as the view fits. */
public class Pipeline implements CompactionStrategy {

    private final List<CompactionStrategy> steps;

    public Pipeline(List<CompactionStrategy> steps) {
        this.steps = List.copyOf(steps);
    }

    @Override
    public List<Message> compact(List<Message> history, int budget) {
        List<Message> view = history;
        for (CompactionStrategy step : steps) {
            if (Turns.tokens(view) <= budget) {
                break;
            }
            view = step.compact(view, budget);
        }
        return view;
    }
}
