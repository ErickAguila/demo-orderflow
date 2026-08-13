package com.deverick.orderflow.dto.order;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(
        UUID productId,
        String sku,
        String name,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal subtotal
) {
}
