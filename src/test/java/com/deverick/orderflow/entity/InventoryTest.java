package com.deverick.orderflow.entity;

import com.deverick.orderflow.shared.exception.InsufficientStockException;
import com.deverick.orderflow.shared.exception.InvalidReservationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class InventoryTest {

    private Inventory inventory;

    @BeforeEach
    void setUp() {
        Product product = Product.builder()
                .sku("NOTEBOOK-001")
                .name("Notebook")
                .description(null)
                .price(new BigDecimal("1000000"))
                .build();

        inventory = new Inventory(product);
    }

    @Test
    //shouldReserveStock -> deberíaReservarStock
    void shouldReserveStock() {

        inventory.increase(10);

        inventory.reserve(3);

        assertEquals(7, inventory.getAvailableQuantity());

        assertEquals(3, inventory.getReservedQuantity());
    }

    @Test
    void shouldReleaseReservedStock() {

        inventory.increase(10);
        inventory.reserve(3);

        inventory.release(3);

        assertEquals(10, inventory.getAvailableQuantity());

        assertEquals(0, inventory.getReservedQuantity());
    }

    @Test
    void shouldConfirmReservedStock() {

        inventory.increase(10);
        inventory.reserve(3);

        inventory.confirm(3);

        assertEquals(7, inventory.getAvailableQuantity());

        assertEquals(0, inventory.getReservedQuantity());
    }

    @Test
    void shouldRejectReservationWhenStockIsInsufficient() {

        inventory.increase(5);

        assertThrows(InsufficientStockException.class, () -> inventory.reserve(10));
    }

    @Test
    void shouldRejectReleaseGreaterThanReservedQuantity() {

        inventory.increase(10);
        inventory.reserve(2);

        assertThrows(InvalidReservationException.class, () -> inventory.release(3));
    }

    @Test
    void shouldRejectConfirmGreaterThanReservedQuantity() {

        inventory.increase(10);
        inventory.reserve(2);

        assertThrows(InvalidReservationException.class, () -> inventory.confirm(3));
    }
}
