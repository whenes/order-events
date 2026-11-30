package br.com.orderevents.order.dto;

import br.com.orderevents.order.domain.OrderStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        UUID customerId,
        OrderStatus status,
        String currency,
        Long totalAmount,
        Instant createdAt,
        List<OrderItemResponse> items
) {
}