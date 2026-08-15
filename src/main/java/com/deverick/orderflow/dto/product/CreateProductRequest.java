package com.deverick.orderflow.dto.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record CreateProductRequest (

        @Schema(
                description = "Código único del producto",
                example = "NOTEBOOK-001"
        )
        @NotBlank(message = "El SKU es obligatorio")
        @Size(max = 50, message = "El SKU no puede superar los 50 caracteres")
        String sku,

        @Schema(
                description = "Nombre del producto",
                example = "Notebook profesional"
        )
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String name,

        @Schema(
                description = "Descripción del producto",
                example = "Notebook para desarrollo de software"
        )
        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
        String description,

        @Schema(
                description = "Precio unitario",
                example = "1299990.00"
        )
        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(
                value = "0.00",
                inclusive = true,
                message = "El precio no puede ser negativo"
        )
        @Digits(
                integer = 13,
                fraction = 2,
                message = "El precio admite hasta 13 enteros y 2 decimales"
        )
        BigDecimal price
) {
}
