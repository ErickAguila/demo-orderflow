package com.deverick.orderflow.service;

import com.deverick.orderflow.dto.order.CreateOrderItemRequest;
import com.deverick.orderflow.dto.order.CreateOrderRequest;
import com.deverick.orderflow.dto.order.OrderResponse;
import com.deverick.orderflow.entity.Order;
import com.deverick.orderflow.entity.OrderStatus;
import com.deverick.orderflow.entity.Product;
import com.deverick.orderflow.mapper.OrderMapper;
import com.deverick.orderflow.repository.OrderRepository;
import com.deverick.orderflow.repository.ProductRepository;
import com.deverick.orderflow.shared.exception.InsufficientStockException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private InventoryService inventoryService;

    @Mock
    private OrderMapper orderMapper;

    private OrderService orderService;

    @BeforeEach
    void setUp() {

        orderService = new OrderService(orderRepository, productRepository, inventoryService, orderMapper);
    }

    @Test
    void shouldCreateOrderSuccessfully() {

        UUID customerId = UUID.randomUUID();

        UUID productId = UUID.randomUUID();

        Product product = Product.builder()
                .sku("NOTEBOOK-001")
                .name("Notebook")
                .price(new BigDecimal("1000.00"))
                .active(true)
            .build();

        CreateOrderRequest request = new CreateOrderRequest(customerId, List.of(new CreateOrderItemRequest(productId, 2)));

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = new OrderResponse(UUID.randomUUID(), "ORD-TEST", customerId, OrderStatus.PENDING_PAYMENT, List.of(), new BigDecimal("2000.00"), new BigDecimal("380.00"), new BigDecimal("2380.00"), 0L, Instant.now());

        when(orderMapper.toResponse(any(Order.class))).thenReturn(response);

        OrderResponse result = orderService.create(request);

        assertNotNull(result);

        assertEquals(OrderStatus.PENDING_PAYMENT, result.status());

        verify(inventoryService).reserveStock(productId, 2);

        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void shouldNotSaveOrderWhenInventoryReservationFails() {

        UUID customerId = UUID.randomUUID();
        UUID productAId = UUID.randomUUID();
        UUID productBId = UUID.randomUUID();

        Product productA = Product.builder()
                .sku("A-001")
                .name("Producto A")
                .active(true)
                .price(new BigDecimal("1000"))
            .build();

        Product productB = Product.builder()
                .sku("B-001")
                .name("Producto B")
                .active(true)
                .price(new BigDecimal("2000"))
            .build();

        CreateOrderRequest request = new CreateOrderRequest(customerId,
                List.of(new CreateOrderItemRequest(productAId, 1),
                        new CreateOrderItemRequest(productBId, 10)
                ));

        when(productRepository.findById(productAId)).thenReturn(Optional.of(productA));
        when(productRepository.findById(productBId)).thenReturn(Optional.of(productB));

        doAnswer(invocation -> {
            UUID productId = invocation.getArgument(0);

            if (productBId.equals(productId)) {
                throw new InsufficientStockException("Stock insuficiente");
            }

            return null;
        }).when(inventoryService).reserveStock(any(UUID.class), anyInt());

        assertThrows(InsufficientStockException.class, () -> orderService.create(request));

        verify(inventoryService).reserveStock(productAId, 1);
        verify(inventoryService).reserveStock(productBId, 10);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldReleaseInventoryWhenCancellingOrder() {

        UUID orderId = UUID.randomUUID();

        UUID customerId = UUID.randomUUID();

        Product product = Product.builder().sku("NOTEBOOK-001").name("Notebook").price(new BigDecimal("1000")).build();

        Order order = new Order(customerId, "ORD-TEST");

        order.addItem(new com.deverick.orderflow.entity.OrderItem(product, 2));

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        when(orderRepository.save(order)).thenReturn(order);

        when(orderMapper.toResponse(order)).thenReturn(new OrderResponse(orderId, "ORD-TEST", customerId, OrderStatus.CANCELLED, List.of(), new BigDecimal("2000"), new BigDecimal("380"), new BigDecimal("2380"), 1L, Instant.now()));

        OrderResponse result = orderService.cancel(orderId);

        assertEquals(OrderStatus.CANCELLED, result.status());

        verify(inventoryService).releaseStock(product.getId(), 2);
    }
}
