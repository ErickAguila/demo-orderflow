package com.deverick.orderflow.dto.product;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String sku,
        String name,
        String description,
        BigDecimal price,
        boolean active,
        Long version,
        Instant createdAt,
        Instant updatedAt
) {
}
