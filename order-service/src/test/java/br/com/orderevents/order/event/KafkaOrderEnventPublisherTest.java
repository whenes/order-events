package br.com.orderevents.order.event;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.support.SendResult;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class KafkaOrderEventPublisherTest {

    @Autowired
    private OrderEventPublisher publisher;

    @Test
    void shouldPublishOrderCreatedEvent() throws Exception {

        UUID orderId = UUID.randomUUID();

        OrderCreated event = new OrderCreated(
                UUID.randomUUID(),
                orderId,
                UUID.randomUUID(),
                "BRL",
                15000L,
                List.of(
                        new OrderCreated.OrderItemData(
                                UUID.randomUUID(),
                                "Product Test",
                                2,
                                7500L
                        )
                ),
                Instant.now()
        );

        CompletableFuture<SendResult<String, OrderCreated>> future =
                publisher.publish(event);

        SendResult<String, OrderCreated> result =
                future.get(10, TimeUnit.SECONDS);

        assertNotNull(result);
        assertEquals("order.created", result.getRecordMetadata().topic());
        assertEquals(orderId.toString(), result.getProducerRecord().key());
        assertTrue(result.getRecordMetadata().offset() >= 0);
    }
}