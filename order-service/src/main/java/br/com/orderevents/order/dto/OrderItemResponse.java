package br.com.orderevents.order.dto;

import java.util.UUID;

public record OrderItemResponse(
        UUID id,
        UUID productId,
        String productName,
        Integer quantity,
        Long unitPrice,
        Long subtotal
) {
}