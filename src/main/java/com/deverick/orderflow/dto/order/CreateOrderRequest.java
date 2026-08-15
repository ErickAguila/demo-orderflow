package com.deverick.orderflow.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

public record CreateOrderRequest(
        @Schema(
                description = "Identificador del cliente",
                example = "11111111-1111-1111-1111-111111111111"
        )
        @NotNull(
                message = "El cliente es obligatorio"
        )
        UUID customerId,

        @Schema(
                description = "Productos incluidos en el pedido"
        )
        @NotEmpty(
                message = "El pedido debe contener al menos un producto"
        )
        List<@Valid CreateOrderItemRequest> items
) {
}
