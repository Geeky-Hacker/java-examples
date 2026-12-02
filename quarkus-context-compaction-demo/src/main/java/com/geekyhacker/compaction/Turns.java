package com.geekyhacker.compaction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Helpers to work with whole turns, so a tool result never loses its call. */
public final class Turns {

    private Turns() {
    }

    public static List<List<Message>> split(List<Message> messages) {
        List<List<Message>> turns = new ArrayList<>();
        for (Message message : messages) {
            if (message.role() == Message.Role.USER || turns.isEmpty()) {
                turns.add(new ArrayList<>());
            }
            turns.get(turns.size() - 1).add(message);
        }
        return turns;
    }

    public static List<Message> flatten(Collection<List<Message>> turns) {
        List<Message> result = new ArrayList<>();
        turns.forEach(result::addAll);
        return result;
    }

    public static int tokens(List<Message> messages) {
        return messages.stream().mapToInt(Message::tokens).sum();
    }
}
