package com.deverick.orderflow.dto.order;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public record CreateOrderItemRequest(
        @Schema(
                description = "Identificador del producto",
                example = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"
        )
        @NotNull(
                message = "El producto es obligatorio"
        )
        UUID productId,

        @Schema(
                description = "Cantidad solicitada",
                example = "2",
                minimum = "1"
        )
        @NotNull(
                message = "La cantidad es obligatoria"
        )
        @Min(
                value = 1,
                message = "La cantidad debe ser mayor que cero"
        )
        Integer quantity) {
}
