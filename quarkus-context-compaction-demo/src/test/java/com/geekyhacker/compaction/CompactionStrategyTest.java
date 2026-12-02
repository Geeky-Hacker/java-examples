package com.geekyhacker.compaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class CompactionStrategyTest {

    private static final int BUDGET = 3000;

    private final List<Message> history = Conversation.incident(17);

    @Test
    void historyIsLargerThanTheBudget() {
        assertTrue(Turns.tokens(history) > BUDGET);
        assertTrue(Conversation.remembersFreeze(history));
    }

    @Test
    void windowForgetsTheFreeze() {
        List<Message> view = new TokenWindow().compact(history, BUDGET);

        assertTrue(Turns.tokens(view) <= BUDGET);
        assertFalse(Conversation.remembersFreeze(view));
    }

    @Test
    void pruningKeepsTheFreezeAndFitsTheBudget() {
        List<Message> view = new ToolOutputPruning(2).compact(history, BUDGET);

        assertTrue(Conversation.remembersFreeze(view));
        assertTrue(Turns.tokens(view) <= BUDGET);
        assertTrue(view.stream().anyMatch(m -> m.text().startsWith("[tool output pruned")));
    }

    @Test
    void pipelineKeepsTheFreeze() {
        CompactionStrategy pipeline = new Pipeline(List.of(new ToolOutputPruning(2), new TokenWindow()));

        List<Message> view = pipeline.compact(history, BUDGET);

        assertTrue(Conversation.remembersFreeze(view));
        assertTrue(Turns.tokens(view) <= BUDGET);
    }

    @Test
    void compactionNeverModifiesTheHistory() {
        int sizeBefore = history.size();
        int tokensBefore = Turns.tokens(history);

        new Pipeline(List.of(new ToolOutputPruning(2), new TokenWindow())).compact(history, BUDGET);

        assertEquals(sizeBefore, history.size());
        assertEquals(tokensBefore, Turns.tokens(history));
    }
}
