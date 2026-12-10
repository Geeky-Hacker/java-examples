package com.geekyhacker.outbox;

import java.util.UUID;

public record OrderCancelled(UUID orderId) {
}
