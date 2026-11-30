package br.com.orderevents.order.service;

import br.com.orderevents.order.dto.OrderResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(OrderService.class)
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Test
    void shouldCreateOrderWithItems() {
        UUID customerId = UUID.randomUUID();

        OrderResponse response = orderService.createOrder(
                customerId,
                "BRL",
                List.of(
                        new br.com.orderevents.order.domain.OrderItem(
                                UUID.randomUUID(),
                                "Notebook",
                                2,
                                350000L
                        ),
                        new br.com.orderevents.order.domain.OrderItem(
                                UUID.randomUUID(),
                                "Mouse",
                                1,
                                15000L
                        )
                )
        );

        assertNotNull(response.id());
        assertEquals(customerId, response.customerId());
        assertEquals("BRL", response.currency());
        assertEquals("CREATED", response.status().name());
        assertEquals(715000L, response.totalAmount());
        assertEquals(2, response.items().size());
    }
}