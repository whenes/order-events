package br.com.orderevents.order.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderItemTest {

    @Test
    void shouldCreateOrderItemWithValidData() {
        UUID productId = UUID.randomUUID();

        OrderItem item = new OrderItem(
                productId, "Notebook", 2, 350000L
        );

        assertEquals(productId, item.getProductId());
        assertEquals("Notebook", item.getProductName());
        assertEquals(2, item.getQuantity());
        assertEquals(350000L, item.getUnitPrice());
        assertEquals(700000L, item.getSubtotal());
    }

    @Test
    void shouldRejectNullProductId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OrderItem(null, "Notebook", 1, 350000L)
        );
    }

    @Test
    void shouldRejectBlankProductName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OrderItem(UUID.randomUUID(), " ", 1, 350000L)
        );
    }

    @Test
    void shouldRejectInvalidQuantity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OrderItem(UUID.randomUUID(), "Notebook", 0, 350000L)
        );
    }

    @Test
    void shouldRejectInvalidUnitPrice() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OrderItem(UUID.randomUUID(), "Notebook", 1, 0L)
        );
    }
}