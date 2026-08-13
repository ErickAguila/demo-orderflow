package com.deverick.orderflow.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record CreateOrderRequest(
        @NotNull(
                message = "El cliente es obligatorio"
        )
        UUID customerId,

        @NotEmpty(
                message = "El pedido debe contener al menos un producto"
        )
        List<@Valid CreateOrderItemRequest> items
) {
}
