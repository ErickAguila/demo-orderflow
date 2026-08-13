package com.deverick.orderflow.service;

import com.deverick.orderflow.dto.inventory.InventoryResponse;
import com.deverick.orderflow.dto.inventory.StockMovementRequest;
import com.deverick.orderflow.entity.Inventory;
import com.deverick.orderflow.entity.Product;
import com.deverick.orderflow.mapper.InventoryMapper;
import com.deverick.orderflow.repository.InventoryRepository;
import com.deverick.orderflow.repository.ProductRepository;
import com.deverick.orderflow.shared.exception.InsufficientStockException;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private InventoryMapper inventoryMapper;

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService(inventoryRepository, productRepository, inventoryMapper);
    }

    @Test
    void shouldIncreaseStockSuccessfully() {

        UUID productId = UUID.randomUUID();

        Product product = Product.builder()
                .sku("NOTEBOOK-001")
                .description("Notebook")
                .price(new BigDecimal("1000000"))
                .build();

        Inventory inventory = new Inventory(product);

        StockMovementRequest request = new StockMovementRequest(10);

        InventoryResponse expected = new InventoryResponse(UUID.randomUUID(), productId, "NOTEBOOK-001", 10, 0, 0L, Instant.now());

        when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(inventory));

        when(inventoryRepository.save(inventory)).thenReturn(inventory);

        when(inventoryMapper.toResponse(inventory)).thenReturn(expected);

        InventoryResponse response = inventoryService.increase(productId, request);

        assertEquals(10, response.availableQuantity());

        verify(inventoryRepository).save(inventory);
    }

    @Test
    void shouldThrowExceptionWhenStockIsInsufficient() {

        UUID productId = UUID.randomUUID();

        Product product = Product.builder()
                .sku("NOTEBOOK-001")
                .description("Notebook")
                .price(new BigDecimal("1000000"))
                .build();

        Inventory inventory = new Inventory(product);

        inventory.increase(5);

        when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(inventory));

        StockMovementRequest request = new StockMovementRequest(10);

        assertThrows(InsufficientStockException.class, () -> inventoryService.decrease(productId, request));

        verify(inventoryRepository, never()).save(any());
    }
}
