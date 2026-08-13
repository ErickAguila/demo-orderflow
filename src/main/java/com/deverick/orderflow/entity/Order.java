package com.deverick.orderflow.entity;

import com.deverick.orderflow.shared.exception.InvalidOrderStatusException;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.19");

    @Id
    private UUID id;

    @Column(name = "order_number", nullable = false, unique = true, length = 50)
    private String orderNumber;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal tax;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal total;

    @Version
    @Column(nullable = false)
    private Long version;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Order(UUID customerId, String orderNumber) {
        this.id = UUID.randomUUID();
        this.customerId = customerId;
        this.orderNumber = orderNumber;
        this.status = OrderStatus.PENDING_PAYMENT;

        this.subtotal = BigDecimal.ZERO;
        this.tax = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;

        this.version = 0L;
    }

    public void addItem(OrderItem item) {

        item.assignTo(this);

        items.add(item);

        calculateTotals();
    }

    private void calculateTotals() {

        subtotal = items.stream().map(OrderItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);

        tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);

        total = subtotal.add(tax);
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

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    public void markAsPaid() {

        if (status != OrderStatus.PENDING_PAYMENT) {
            throw new InvalidOrderStatusException("No se puede marcar como pagado un pedido con estado " + status);
        }

        status = OrderStatus.PAID;
    }

    public void cancel() {

        if (status != OrderStatus.PENDING_PAYMENT) {
            throw new InvalidOrderStatusException("No se puede cancelar un pedido con estado " + status);
        }

        status = OrderStatus.CANCELLED;
    }

}
