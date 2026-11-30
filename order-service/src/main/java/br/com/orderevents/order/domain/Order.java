package br.com.orderevents.order.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status;

    @Column(nullable = false)
    private String currency;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<OrderItem> items = new ArrayList<>();

    protected Order() {
    }

    public Order(UUID customerId, String currency) {
        if (customerId == null) {
            throw new IllegalArgumentException("Customer ID is required");
        }

        if (currency == null || !currency.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Currency must be a valid 3-letter uppercase code");
        }

        this.customerId = customerId;
        this.currency = currency;
        this.status = OrderStatus.CREATED;
        this.createdAt = Instant.now();
    }

    public void addItem(OrderItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Order item is required");
        }

        if (status != OrderStatus.CREATED) {
            throw new IllegalStateException("Items can only be added to orders in CREATED status");
        }

        item.assignToOrder(this);
        items.add(item);
    }

    public void requestPayment() {
        if (status != OrderStatus.CREATED) {
            throw new IllegalStateException(
                    "Payment can only be requested for CREATED orders"
            );
        }

        if (items.isEmpty()) {
            throw new IllegalStateException(
                    "Cannot request payment for an order without items"
            );
        }

        this.status = OrderStatus.PAYMENT_PENDING;
    }

    public void approvePayment() {
        if (status != OrderStatus.PAYMENT_PENDING) {
            throw new IllegalStateException(
                    "Only orders with pending payment can be approved"
            );
        }

        this.status = OrderStatus.PAYMENT_APPROVED;
    }

    public void rejectPayment() {
        if (status != OrderStatus.PAYMENT_PENDING) {
            throw new IllegalStateException(
                    "Only orders with pending payment can be rejected"
            );
        }

        this.status = OrderStatus.PAYMENT_REJECTED;
    }

    public Long getTotalAmount() {
        return items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(0L, Math::addExact);
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public UUID getId() {
        return id;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getCurrency() {
        return currency;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}