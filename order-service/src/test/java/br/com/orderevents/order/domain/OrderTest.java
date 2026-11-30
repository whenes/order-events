package br.com.orderevents.order.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    @Test
    void shouldCreateOrderWithInitialStatus() {
        UUID customerId = UUID.randomUUID();

        Order order = new Order(customerId, "BRL");

        assertNull(order.getId());
        assertEquals(customerId, order.getCustomerId());
        assertEquals("BRL", order.getCurrency());
        assertEquals(OrderStatus.CREATED, order.getStatus());
        assertNotNull(order.getCreatedAt());
        assertTrue(order.getItems().isEmpty());
    }

    @Test
    void shouldAddItemsAndCalculateTotalAmount() {
        Order order = new Order(UUID.randomUUID(), "BRL");

        OrderItem item1 = new OrderItem(
                UUID.randomUUID(), "Notebook", 2, 350000L
        );

        OrderItem item2 = new OrderItem(
                UUID.randomUUID(), "Mouse", 1, 15000L
        );

        order.addItem(item1);
        order.addItem(item2);

        assertEquals(2, order.getItems().size());
        assertEquals(700000L, item1.getSubtotal());
        assertEquals(15000L, item2.getSubtotal());
        assertEquals(715000L, order.getTotalAmount());
    }

    @Test
    void shouldNotAllowExternalModificationOfItems() {
        Order order = new Order(UUID.randomUUID(), "BRL");

        OrderItem item = new OrderItem(
                UUID.randomUUID(), "Notebook", 1, 350000L
        );

        order.addItem(item);

        assertThrows(
                UnsupportedOperationException.class,
                () -> order.getItems().add(
                        new OrderItem(UUID.randomUUID(), "Mouse", 1, 15000L)
                )
        );
    }

    @Test
    void shouldRejectNullCustomerId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Order(null, "BRL")
        );
    }

    @Test
    void shouldRejectInvalidCurrency() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Order(UUID.randomUUID(), "brl")
        );
    }

    @Test
    void shouldRejectNullOrderItem() {
        Order order = new Order(UUID.randomUUID(), "BRL");

        assertThrows(
                IllegalArgumentException.class,
                () -> order.addItem(null)
        );
    }

    @Test
    void shouldRequestPaymentWhenOrderHasItems() {
        Order order = new Order(UUID.randomUUID(), "BRL");

        order.addItem(new OrderItem(
                UUID.randomUUID(), "Notebook", 1, 350000L
        ));

        order.requestPayment();

        assertEquals(OrderStatus.PAYMENT_PENDING, order.getStatus());
    }

    @Test
    void shouldApprovePaymentWhenPaymentIsPending() {
        Order order = createOrderWithItems();
        order.requestPayment();

        order.approvePayment();

        assertEquals(OrderStatus.PAYMENT_APPROVED, order.getStatus());
    }

    @Test
    void shouldRejectPaymentWhenPaymentIsPending() {
        Order order = createOrderWithItems();
        order.requestPayment();

        order.rejectPayment();

        assertEquals(OrderStatus.PAYMENT_REJECTED, order.getStatus());
    }

    @Test
    void shouldNotRequestPaymentWithoutItems() {
        Order order = new Order(UUID.randomUUID(), "BRL");

        assertThrows(
                IllegalStateException.class,
                order::requestPayment
        );
    }

    @Test
    void shouldNotApprovePaymentWhenOrderIsNotPending() {
        Order order = createOrderWithItems();

        assertThrows(
                IllegalStateException.class,
                order::approvePayment
        );
    }

    @Test
    void shouldNotRejectPaymentWhenOrderIsNotPending() {
        Order order = createOrderWithItems();

        assertThrows(
                IllegalStateException.class,
                order::rejectPayment
        );
    }

    private Order createOrderWithItems() {
        Order order = new Order(UUID.randomUUID(), "BRL");

        order.addItem(new OrderItem(
                UUID.randomUUID(), "Notebook", 1, 350000L
        ));

        return order;
    }

    @Test
    void shouldNotAllowAddingItemsAfterPaymentRequest() {
        Order order = createOrderWithItems();

        order.requestPayment();

        assertThrows(
                IllegalStateException.class,
                () -> order.addItem(new OrderItem(
                        UUID.randomUUID(), "Mouse", 1, 15000L
                ))
        );
    }
}