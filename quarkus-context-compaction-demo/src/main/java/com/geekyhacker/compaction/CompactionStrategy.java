package com.geekyhacker.compaction;

import java.util.List;

public interface CompactionStrategy {

    /** Returns the view sent to the model. The history is never modified. */
    List<Message> compact(List<Message> history, int budgetTokens);
}
