package com.deverick.orderflow.service;

import com.deverick.orderflow.dto.product.CreateProductRequest;
import com.deverick.orderflow.dto.product.ProductResponse;
import com.deverick.orderflow.entity.Product;
import com.deverick.orderflow.mapper.ProductMapper;
import com.deverick.orderflow.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Patrón AAA: Arrange, Act, Assert
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(
                productRepository,
                productMapper
        );
    }

    @Test
    void shouldCreateProductSuccessfully() {

        // Arrange
        CreateProductRequest request =
                new CreateProductRequest(
                        "NOTEBOOK-001",
                        "Notebook profesional",
                        "Notebook para desarrollo",
                        new BigDecimal("1299990")
                );

        Product product = Product.builder()
                .sku("NOTEBOOK-001")
                .name("Notebook profesional")
                .description("Notebook para desarrollo")
                .price(new BigDecimal("1299990"))
                .build();

        UUID productId = UUID.randomUUID();

        ProductResponse expectedResponse =
                new ProductResponse(
                        productId,
                        "NOTEBOOK-001",
                        "Notebook profesional",
                        "Notebook para desarrollo",
                        new BigDecimal("1299990"),
                        true,
                        0L,
                        Instant.now(),
                        Instant.now()
                );

        when(productRepository.existsBySkuIgnoreCase("NOTEBOOK-001"))
                .thenReturn(false);

        when(productMapper.toEntity(request))
                .thenReturn(product);

        when(productRepository.save(product))
                .thenReturn(product);

        when(productMapper.toResponse(product))
                .thenReturn(expectedResponse);

        // Act
        ProductResponse response =
                productService.create(request);

        // Assert
        assertNotNull(response);

        assertEquals(
                "NOTEBOOK-001",
                response.sku()
        );

        assertEquals(
                "Notebook profesional",
                response.name()
        );

        verify(productRepository)
                .existsBySkuIgnoreCase("NOTEBOOK-001");

        verify(productRepository)
                .save(product);
    }
}
