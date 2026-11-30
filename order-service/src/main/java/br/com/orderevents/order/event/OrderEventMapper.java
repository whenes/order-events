package br.com.orderevents.order.event;

import br.com.orderevents.order.domain.Order;
import br.com.orderevents.order.domain.OrderItem;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class OrderEventMapper {

    private OrderEventMapper() {
    }

    public static OrderCreated toOrderCreated(Order order) {

        List<OrderCreated.OrderItemData> items = order.getItems()
                .stream()
                .map(OrderEventMapper::toItemData)
                .toList();

        return new OrderCreated(
                UUID.randomUUID(),
                order.getId(),
                order.getCustomerId(),
                order.getCurrency(),
                order.getTotalAmount(),
                items,
                Instant.now()
        );
    }

    private static OrderCreated.OrderItemData toItemData(OrderItem item) {
        return new OrderCreated.OrderItemData(
                item.getProductId(),
                item.getProductName(),
                item.getQuantity(),
                item.getUnitPrice()
        );
    }
}