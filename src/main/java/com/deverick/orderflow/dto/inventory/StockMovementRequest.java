package com.deverick.orderflow.dto.inventory;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockMovementRequest(
        @NotNull(message = "La cantidad es obligatoria")
        @Min(
                value = 1,
                message = "La cantidad debe ser mayor que cero"
        )
        Integer quantity
) {
}
