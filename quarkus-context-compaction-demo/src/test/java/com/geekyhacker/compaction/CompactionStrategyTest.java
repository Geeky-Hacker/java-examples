package com.geekyhacker.compaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class CompactionStrategyTest {

    private static final int BUDGET = 1500;

    private final List<Message> history = SreConversation.build();

    @Test
    void fullHistoryContainsTheRuleButDoesNotFitTheBudget() {
        assertTrue(SreConversation.containsRule(history));
        assertTrue(TokenEstimator.estimate(history) > BUDGET);
    }

    @Test
    void messageWindowForgetsTheRule() {
        List<Message> view = new MessageWindow(3).compact(history);

        assertFalse(SreConversation.containsRule(view));
    }

    @Test
    void tokenWindowFitsTheBudgetButForgetsTheRule() {
        List<Message> view = new TokenWindow(BUDGET).compact(history);

        assertTrue(TokenEstimator.estimate(view) <= BUDGET);
        assertFalse(SreConversation.containsRule(view));
    }

    @Test
    void toolOutputPruningKeepsTheRuleAndFitsTheBudget() {
        List<Message> view = new ToolOutputPruning(1).compact(history);

        assertTrue(SreConversation.containsRule(view));
        assertTrue(TokenEstimator.estimate(view) <= BUDGET);
        assertEquals(history.size(), view.size());
    }

    @Test
    void pruningReplacesOldToolOutputsWithStubs() {
        List<Message> view = new ToolOutputPruning(1).compact(history);

        long stubs = view.stream()
                .filter(m -> m.role() == Message.Role.TOOL)
                .filter(m -> m.text().startsWith("[pruned tool output"))
                .count();
        assertEquals(10, stubs);
    }
}
