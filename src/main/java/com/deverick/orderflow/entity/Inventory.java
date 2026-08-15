package com.deverick.orderflow.entity;

import com.deverick.orderflow.shared.exception.InsufficientStockException;
import com.deverick.orderflow.shared.exception.InvalidReservationException;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inventory")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inventory {
    @Id
    private UUID id;

    /*
    * fetch = FetchTYPE.lazy
    * Cuando cargues Inventory, no cargues inmediatamente el Product. Hazlo solo cuando realmente lo necesite.
    * */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;

    @Column(name = "available_quantity", nullable = false)
    private Integer availableQuantity;

    @Column(name = "reserved_quantity", nullable = false)
    private Integer reservedQuantity;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Inventory(Product product) {
        this.product = product;
        this.availableQuantity = 0;
        this.reservedQuantity = 0;
    }

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();

        if (id == null) {
            id = UUID.randomUUID();
        }

        if (version == null) {
            version = 0L;
        }

        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    public void increase(int quantity) {
        validatePositiveQuantity(quantity);
        availableQuantity += quantity;
    }

    public void decrease(int quantity) {
        validatePositiveQuantity(quantity);

        if (quantity > availableQuantity) {
            throw new InsufficientStockException(
                    "Stock insuficiente. Disponible: "
                            + availableQuantity
                            + ", solicitado: "
                            + quantity
            );
        }

        availableQuantity -= quantity;
    }

    public void reserve(int quantity) {

        validatePositiveQuantity(quantity);

        if (quantity > availableQuantity) {
            throw new InsufficientStockException("Stock insuficiente. Disponible: " + availableQuantity + ", solicitado: " + quantity);
        }

        availableQuantity -= quantity;
        reservedQuantity += quantity;
    }

    public void release(int quantity) {

        validatePositiveQuantity(quantity);

        if (quantity > reservedQuantity) {
            throw new InvalidReservationException("No existen suficientes unidades reservadas");
        }

        reservedQuantity -= quantity;
        availableQuantity += quantity;
    }

    public void confirm(int quantity) {

        validatePositiveQuantity(quantity);

        if (quantity > reservedQuantity) {
            throw new InvalidReservationException("No existen suficientes unidades reservadas");
        }

        reservedQuantity -= quantity;
    }

    private void validatePositiveQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
    }
}
