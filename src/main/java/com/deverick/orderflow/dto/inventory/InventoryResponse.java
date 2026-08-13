package com.deverick.orderflow.dto.inventory;

import java.time.Instant;
import java.util.UUID;

public record InventoryResponse(
        UUID id,
        UUID productId,
        String sku,
        Integer availableQuantity,
        Integer reservedQuantity,
        Long version,
        Instant updatedAt
) {
}
