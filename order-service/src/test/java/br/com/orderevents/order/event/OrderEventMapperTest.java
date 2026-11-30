package br.com.orderevents.order.event;

import br.com.orderevents.order.domain.Order;
import br.com.orderevents.order.domain.OrderItem;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderEventMapperTest {

    @Test
    void shouldMapOrderToOrderCreatedEvent() {
        UUID customerId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        Order order = new Order(customerId, "BRL");

        order.addItem(new OrderItem(
                productId,
                "Notebook",
                2,
                350000L
        ));

        OrderCreated event = OrderEventMapper.toOrderCreated(order);

        assertNotNull(event.eventId());
        assertEquals(customerId, event.customerId());
        assertEquals("BRL", event.currency());
        assertEquals(700000L, event.totalAmount());
        assertNotNull(event.occurredAt());

        assertEquals(1, event.items().size());

        OrderCreated.OrderItemData item = event.items().get(0);

        assertEquals(productId, item.productId());
        assertEquals("Notebook", item.productName());
        assertEquals(2, item.quantity());
        assertEquals(350000L, item.unitPrice());
    }

    @Test
    void shouldGenerateDifferentEventIdsForDifferentEvents() {
        Order order = new Order(UUID.randomUUID(), "BRL");

        order.addItem(new OrderItem(
                UUID.randomUUID(),
                "Mouse",
                1,
                5000L
        ));

        OrderCreated firstEvent = OrderEventMapper.toOrderCreated(order);
        OrderCreated secondEvent = OrderEventMapper.toOrderCreated(order);

        assertNotEquals(firstEvent.eventId(), secondEvent.eventId());
    }
}