package com.geekyhacker.outbox;

import java.util.UUID;

public record OrderPlaced(UUID orderId, String sku) {
}
