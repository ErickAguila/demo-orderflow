package com.deverick.orderflow.dto.product;

import jakarta.validation.constraints.NotNull;

public record UpdateProductStatusRequest(
        @NotNull(message = "El estado es obligatorio")
        Boolean active
) {
}
