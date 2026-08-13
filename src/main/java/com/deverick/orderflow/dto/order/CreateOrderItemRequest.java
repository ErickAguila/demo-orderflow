package com.deverick.orderflow.dto.order;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateOrderItemRequest(
    @NotNull(
        message = "El producto es obligatorio"
    )
    UUID productId,

     @NotNull(
         message = "La cantidad es obligatoria"
     )
     @Min(
         value = 1,
         message = "La cantidad debe ser mayor que cero"
     )
     Integer quantity) {
}
