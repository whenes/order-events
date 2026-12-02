package br.com.orderevents.order.service;

import br.com.orderevents.order.domain.OrderItem;
import br.com.orderevents.order.outbox.OutboxEvent;
import br.com.orderevents.order.repository.OrderRepository;
import br.com.orderevents.order.repository.OutboxEventRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({
        OrderService.class,
        OrderServiceAtomicityTest.JacksonTestConfiguration.class
})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class OrderServiceAtomicityTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @MockitoBean
    private OutboxEventRepository outboxEventRepository;

    @Test
    void shouldRollbackOrderWhenOutboxPersistenceFails() {

        long initialOrderCount = orderRepository.count();

        doThrow(new IllegalStateException("Simulated Outbox failure"))
                .when(outboxEventRepository)
                .save(any(OutboxEvent.class));

        assertThrows(
                IllegalStateException.class,
                () -> orderService.createOrder(
                        UUID.randomUUID(),
                        "BRL",
                        List.of(
                                new OrderItem(
                                        UUID.randomUUID(),
                                        "Notebook",
                                        1,
                                        350000L
                                )
                        )
                )
        );

        assertEquals(initialOrderCount, orderRepository.count());
    }

    @TestConfiguration
    static class JacksonTestConfiguration {

        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper();
        }
    }
}