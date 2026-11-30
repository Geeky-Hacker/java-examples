package com.geekyhacker.compaction;

import java.util.List;

public final class TokenEstimator {

    private TokenEstimator() {
    }

    /** Rough estimate: about 4 characters per token. */
    public static int estimate(List<Message> messages) {
        int total = 0;
        for (Message message : messages) {
            total += (message.text().length() + 3) / 4;
        }
        return total;
    }
}
