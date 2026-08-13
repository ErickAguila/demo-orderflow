package com.deverick.orderflow.entity;

import com.deverick.orderflow.shared.exception.InvalidOrderStatusException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    @Test
    void shouldCalculateOrderTotals() {
        Product product = Product.builder().sku("NOTEBOOK-001").name("Notebook").description(null).price(new BigDecimal("1000.00")).build();

        OrderItem item = new OrderItem(product, 2);

        Order order = new Order(UUID.randomUUID(), "ORD-TEST-001");

        order.addItem(item);

        assertEquals(new BigDecimal("2000.00"), order.getSubtotal());

        assertEquals(new BigDecimal("380.00"), order.getTax());

        assertEquals(new BigDecimal("2380.00"), order.getTotal());

        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());

        assertEquals(1, order.getItems().size());
    }

    @Test
    void shouldCancelPendingOrder() {

        Order order = new Order(UUID.randomUUID(), "ORD-TEST-001");

        order.cancel();

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void shouldRejectCancellationWhenOrderIsPaid() {

        Order order = new Order(UUID.randomUUID(), "ORD-TEST-001");

        order.markAsPaid();

        assertThrows(InvalidOrderStatusException.class, order::cancel);
    }

    @Test
    void shouldMarkPendingOrderAsPaid() {

        Order order = new Order(UUID.randomUUID(), "ORD-TEST-001");

        order.markAsPaid();

        assertEquals(OrderStatus.PAID, order.getStatus());
    }
}
