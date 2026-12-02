package br.com.orderevents.order.repository;

import br.com.orderevents.order.outbox.OutboxEvent;
import br.com.orderevents.order.outbox.OutboxStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import jakarta.persistence.EntityManager;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class OutboxEventRepositoryTest {

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private EntityManager entityManager;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldPersistAndRetrieveOutboxEventWithJsonPayload() {
        UUID eventId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("eventId", eventId.toString());
        payload.put("orderId", orderId.toString());
        payload.put("customerId", customerId.toString());
        payload.put("totalAmount", 715000L);

        OutboxEvent event = new OutboxEvent(
                eventId,
                "ORDER",
                orderId,
                "OrderCreated.v1",
                payload
        );

        outboxEventRepository.saveAndFlush(event);

        entityManager.clear();

        OutboxEvent foundEvent = outboxEventRepository.findById(eventId)
                .orElseThrow();

        assertEquals(eventId, foundEvent.getId());
        assertEquals("ORDER", foundEvent.getAggregateType());
        assertEquals(orderId, foundEvent.getAggregateId());
        assertEquals("OrderCreated.v1", foundEvent.getEventType());

        assertEquals(OutboxStatus.PENDING, foundEvent.getStatus());
        assertEquals(0, foundEvent.getRetryCount());

        assertNotNull(foundEvent.getCreatedAt());
        assertNotNull(foundEvent.getNextAttemptAt());

        assertEquals(
                eventId.toString(),
                foundEvent.getPayload().get("eventId").asString()
        );

        assertEquals(
                orderId.toString(),
                foundEvent.getPayload().get("orderId").asString()
        );

        assertEquals(
                customerId.toString(),
                foundEvent.getPayload().get("customerId").asString()
        );

        assertEquals(
                715000L,
                foundEvent.getPayload().get("totalAmount").asLong()
        );
    }

    @Test
    void shouldPersistOutboxEventStateChanges() {
        UUID eventId = UUID.randomUUID();

        OutboxEvent event = new OutboxEvent(
                eventId,
                "ORDER",
                UUID.randomUUID(),
                "OrderCreated.v1",
                objectMapper.createObjectNode().put("totalAmount", 715000L)
        );

        event.markAsProcessing();
        event.recordFailure("Kafka unavailable");

        var retryAt = java.time.Instant.now()
                .plusSeconds(60)
                .truncatedTo(java.time.temporal.ChronoUnit.MICROS);

        event.scheduleRetry(retryAt);

        outboxEventRepository.saveAndFlush(event);

        entityManager.clear();

        OutboxEvent foundEvent = outboxEventRepository.findById(eventId)
                .orElseThrow();

        assertEquals(OutboxStatus.PENDING, foundEvent.getStatus());
        assertEquals(1, foundEvent.getRetryCount());
        assertEquals("Kafka unavailable", foundEvent.getLastError());
        assertEquals(retryAt, foundEvent.getNextAttemptAt());
        assertNull(foundEvent.getPublishedAt());
    }

    @Test
    void shouldPersistPublishedOutboxEvent() {
        UUID eventId = UUID.randomUUID();

        OutboxEvent event = new OutboxEvent(
                eventId,
                "ORDER",
                UUID.randomUUID(),
                "OrderCreated.v1",
                objectMapper.createObjectNode().put("totalAmount", 715000L)
        );

        event.markAsProcessing();
        event.recordFailure("First attempt failed");
        event.scheduleRetry(java.time.Instant.now().plusSeconds(60));

        event.markAsProcessing();
        event.markAsPublished();

        outboxEventRepository.saveAndFlush(event);

        entityManager.clear();

        OutboxEvent foundEvent = outboxEventRepository.findById(eventId)
                .orElseThrow();

        assertEquals(OutboxStatus.PUBLISHED, foundEvent.getStatus());
        assertEquals(1, foundEvent.getRetryCount());
        assertNotNull(foundEvent.getPublishedAt());
        assertNull(foundEvent.getLastError());
    }
}
