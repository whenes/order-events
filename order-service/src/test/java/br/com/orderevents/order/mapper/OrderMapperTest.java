package br.com.orderevents.order.mapper;

import br.com.orderevents.order.domain.Order;
import br.com.orderevents.order.domain.OrderItem;
import br.com.orderevents.order.domain.OrderStatus;
import br.com.orderevents.order.dto.OrderResponse;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderMapperTest {

    @Test
    void shouldMapOrderToResponse() {
        UUID customerId = UUID.randomUUID();

        Order order = new Order(customerId, "BRL");

        order.addItem(new OrderItem(
                UUID.randomUUID(),
                "Notebook",
                2,
                350000L
        ));

        order.addItem(new OrderItem(
                UUID.randomUUID(),
                "Mouse",
                1,
                15000L
        ));

        OrderResponse response = OrderMapper.toResponse(order);

        assertNotNull(response);
        assertEquals(customerId, response.customerId());
        assertEquals(OrderStatus.CREATED, response.status());
        assertEquals("BRL", response.currency());
        assertEquals(715000L, response.totalAmount());
        assertNotNull(response.createdAt());

        assertEquals(2, response.items().size());

        assertEquals("Notebook", response.items().get(0).productName());
        assertEquals(700000L, response.items().get(0).subtotal());

        assertEquals("Mouse", response.items().get(1).productName());
        assertEquals(15000L, response.items().get(1).subtotal());
    }
}