package com.geekyhacker.compaction;

import java.util.ArrayList;
import java.util.List;

public interface CompactionStrategy {

    List<Message> compact(List<Message> history);

    /** A turn starts at every user message. */
    static List<List<Message>> turns(List<Message> history) {
        List<List<Message>> turns = new ArrayList<>();
        for (Message message : history) {
            if (message.role() == Message.Role.USER || turns.isEmpty()) {
                turns.add(new ArrayList<>());
            }
            turns.get(turns.size() - 1).add(message);
        }
        return turns;
    }
}
