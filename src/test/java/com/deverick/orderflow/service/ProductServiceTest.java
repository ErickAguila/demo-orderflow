package com.deverick.orderflow.service;

import com.deverick.orderflow.dto.product.CreateProductRequest;
import com.deverick.orderflow.dto.product.ProductResponse;
import com.deverick.orderflow.dto.product.UpdateProductRequest;
import com.deverick.orderflow.dto.product.UpdateProductStatusRequest;
import com.deverick.orderflow.entity.Product;
import com.deverick.orderflow.mapper.ProductMapper;
import com.deverick.orderflow.repository.ProductRepository;
import com.deverick.orderflow.shared.exception.DuplicateResourceException;
import com.deverick.orderflow.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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

    @Test
    void shouldUpdateProductSuccessfully() {

        // Arrange
        UUID id = UUID.randomUUID();

        UpdateProductRequest request =
                new UpdateProductRequest(
                        "notebook-001",
                        "Notebook actualizado",
                        "Nueva descripción",
                        new BigDecimal("1399990")
                );

        Product product = Product.builder()
                .sku("NOTEBOOK-001")
                .name("Notebook")
                .description("Descripción anterior")
                .price(new BigDecimal("1299990"))
                .build();

        ProductResponse expectedResponse =
                new ProductResponse(
                        id,
                        "NOTEBOOK-001",
                        "Notebook actualizado",
                        "Nueva descripción",
                        new BigDecimal("1399990"),
                        true,
                        1L,
                        Instant.now(),
                        Instant.now()
                );

        when(productRepository.findById(id))
                .thenReturn(Optional.of(product));

        when(
                productRepository
                        .existsBySkuIgnoreCaseAndIdNot(
                                "NOTEBOOK-001",
                                id
                        )
        ).thenReturn(false);

        when(productRepository.save(product))
                .thenReturn(product);

        when(productMapper.toResponse(product))
                .thenReturn(expectedResponse);

        // Act
        ProductResponse response =
                productService.update(id, request);

        // Assert
        assertNotNull(response);

        assertEquals(
                "Notebook actualizado",
                response.name()
        );

        verify(productRepository)
                .findById(id);

        verify(productMapper)
                .updateEntity(request, product);

        verify(productRepository)
                .save(product);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingProduct() {

        UUID id = UUID.randomUUID();

        UpdateProductRequest request =
                new UpdateProductRequest(
                        "NOTEBOOK-001",
                        "Notebook",
                        null,
                        new BigDecimal("1000000")
                );

        when(productRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.update(id, request)
        );

        verify(
                productRepository,
                never()
        ).save(any());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingToExistingSku() {

        UUID id = UUID.randomUUID();
        Product product = Product.builder()
                .sku("OLD-001")
                .name("Notebook")
                .description(null)
                .price(new BigDecimal("1000000"))
                .build();

        UpdateProductRequest request =
                new UpdateProductRequest(
                        "OTHER-001",
                        "Notebook",
                        null,
                        new BigDecimal("1000000")
                );

        when(productRepository.findById(id))
                .thenReturn(Optional.of(product));

        when(
                productRepository
                        .existsBySkuIgnoreCaseAndIdNot(
                                "OTHER-001",
                                id
                        )
        ).thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> productService.update(id, request)
        );

        verify(
                productRepository,
                never()
        ).save(any());
    }

    @Test
    void shouldDeactivateProductSuccessfully() {

        UUID id = UUID.randomUUID();

        Product product = Product.builder()
                .name("NOTEBOOK-001")
                .description("Notebook")
                .price(new BigDecimal("1000000"))
                .build();

        UpdateProductStatusRequest request =
                new UpdateProductStatusRequest(false);

        ProductResponse expectedResponse =
                new ProductResponse(
                        id,
                        "NOTEBOOK-001",
                        "Notebook",
                        null,
                        new BigDecimal("1000000"),
                        false,
                        1L,
                        Instant.now(),
                        Instant.now()
                );

        when(productRepository.findById(id))
                .thenReturn(Optional.of(product));

        when(productRepository.save(product))
                .thenReturn(product);

        when(productMapper.toResponse(product))
                .thenReturn(expectedResponse);

        ProductResponse response =
                productService.updateStatus(
                        id,
                        request
                );

        assertFalse(response.active());

        verify(productRepository)
                .findById(id);

        verify(productRepository)
                .save(product);
    }
}
