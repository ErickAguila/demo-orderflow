package com.deverick.orderflow.mapper;

import com.deverick.orderflow.dto.product.CreateProductRequest;
import com.deverick.orderflow.dto.product.ProductResponse;
import com.deverick.orderflow.dto.product.UpdateProductRequest;
import com.deverick.orderflow.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {
    public Product toEntity(CreateProductRequest request) {
        return Product.builder()
                .sku(request.sku().trim().toUpperCase())
                .name(request.name().trim())
                .description(normalizeDescription(request.description()))
                .price(request.price())
                .build();
    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.isActive(),
                product.getVersion(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    public void updateEntity(
            UpdateProductRequest request,
            Product product
    ) {
        product.update(
                request.sku().trim().toUpperCase(),
                request.name().trim(),
                normalizeDescription(request.description()),
                request.price()
        );
    }

    private String normalizeDescription(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }

        return description.trim();
    }
}
