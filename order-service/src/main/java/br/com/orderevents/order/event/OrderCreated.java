package br.com.orderevents.order.event;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderCreated(
        UUID eventId,
        UUID orderId,
        UUID customerId,
        String currency,
        Long totalAmount,
        List<OrderItemData> items,
        Instant occurredAt
) {

    public record OrderItemData(
            UUID productId,
            String productName,
            Integer quantity,
            Long unitPrice
    ) {}
}