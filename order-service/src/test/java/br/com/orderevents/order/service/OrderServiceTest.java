package br.com.orderevents.order.service;

import br.com.orderevents.order.dto.OrderResponse;
import br.com.orderevents.order.outbox.OutboxStatus;
import br.com.orderevents.order.repository.OutboxEventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({
        OrderService.class,
        OrderServiceTest.JacksonTestConfiguration.class
})
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @TestConfiguration
    static class JacksonTestConfiguration {

        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper();
        }
    }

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

        var outboxEvents = outboxEventRepository.findAll()
                .stream()
                .filter(event -> response.id().equals(event.getAggregateId()))
                .toList();

        assertEquals(1, outboxEvents.size());

        var outboxEvent = outboxEvents.getFirst();

        assertEquals(response.id(), outboxEvent.getAggregateId());
        assertEquals(
                response.id().toString(),
                outboxEvent.getPayload().get("orderId").asString()
        );

        assertEquals(
                outboxEvent.getId().toString(),
                outboxEvent.getPayload().get("eventId").asString()
        );

        assertEquals(OutboxStatus.PENDING, outboxEvent.getStatus());
    }
}