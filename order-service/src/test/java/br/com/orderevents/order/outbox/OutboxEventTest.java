package br.com.orderevents.order.outbox;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OutboxEventTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldCreateOutboxEventWithInitialState() {
        UUID id = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();
        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("orderId", aggregateId.toString());

        OutboxEvent event = new OutboxEvent(
                id,
                "ORDER",
                aggregateId,
                "OrderCreated.v1",
                payload
        );

        assertEquals(id, event.getId());
        assertEquals("ORDER", event.getAggregateType());
        assertEquals(aggregateId, event.getAggregateId());
        assertEquals("OrderCreated.v1", event.getEventType());
        assertEquals(OutboxStatus.PENDING, event.getStatus());
        assertEquals(0, event.getRetryCount());
        assertNotNull(event.getCreatedAt());
        assertNotNull(event.getNextAttemptAt());
        assertNull(event.getPublishedAt());
        assertNull(event.getLastError());
    }

    @Test
    void shouldNotAllowExternalModificationOfOriginalPayload() {
        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("status", "CREATED");

        OutboxEvent event = createOutboxEvent(payload);

        payload.put("status", "MODIFIED");

        assertEquals("CREATED", event.getPayload().get("status").asString());
    }

    @Test
    void shouldNotAllowExternalModificationOfReturnedPayload() {
        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("status", "CREATED");

        OutboxEvent event = createOutboxEvent(payload);

        event.getPayload().asObject().put("status", "MODIFIED");

        assertEquals("CREATED", event.getPayload().get("status").asString());
    }

    private OutboxEvent createOutboxEvent(ObjectNode payload) {
        return new OutboxEvent(
                UUID.randomUUID(),
                "ORDER",
                UUID.randomUUID(),
                "OrderCreated.v1",
                payload
        );
    }

    @Test
    void shouldMarkEventAsProcessing() {
        OutboxEvent event = createOutboxEvent(
                objectMapper.createObjectNode()
        );

        event.markAsProcessing();

        assertEquals(OutboxStatus.PROCESSING, event.getStatus());
    }

    @Test
    void shouldMarkEventAsPublished() {
        OutboxEvent event = createOutboxEvent(
                objectMapper.createObjectNode()
        );

        event.markAsProcessing();
        event.markAsPublished();

        assertEquals(OutboxStatus.PUBLISHED, event.getStatus());
        assertNotNull(event.getPublishedAt());
        assertNull(event.getLastError());
    }

    @Test
    void shouldNotMarkEventAsProcessingWhenItIsNotPending() {
        OutboxEvent event = createOutboxEvent(
                objectMapper.createObjectNode()
        );

        event.markAsProcessing();

        assertThrows(
                IllegalStateException.class,
                event::markAsProcessing
        );
    }

    @Test
    void shouldNotMarkEventAsPublishedWhenItIsNotProcessing() {
        OutboxEvent event = createOutboxEvent(
                objectMapper.createObjectNode()
        );

        assertThrows(
                IllegalStateException.class,
                event::markAsPublished
        );
    }

    @Test
    void shouldRecordFailureAndIncrementRetryCount() {
        OutboxEvent event = createOutboxEvent(
                objectMapper.createObjectNode()
        );

        event.markAsProcessing();
        event.recordFailure("Kafka unavailable");

        assertEquals(1, event.getRetryCount());
        assertEquals("Kafka unavailable", event.getLastError());
        assertEquals(OutboxStatus.PROCESSING, event.getStatus());
    }

    @Test
    void shouldScheduleRetryAndReturnToPending() {
        OutboxEvent event = createOutboxEvent(
                objectMapper.createObjectNode()
        );

        event.markAsProcessing();
        event.recordFailure("Kafka unavailable");

        var nextAttemptAt = event.getCreatedAt().plusSeconds(30);

        event.scheduleRetry(nextAttemptAt);

        assertEquals(OutboxStatus.PENDING, event.getStatus());
        assertEquals(1, event.getRetryCount());
        assertEquals("Kafka unavailable", event.getLastError());
        assertEquals(nextAttemptAt, event.getNextAttemptAt());
    }

    @Test
    void shouldMarkEventAsFailed() {
        OutboxEvent event = createOutboxEvent(
                objectMapper.createObjectNode()
        );

        event.markAsProcessing();
        event.recordFailure("Maximum retries exceeded");
        event.markAsFailed("Maximum retries exceeded");

        assertEquals(OutboxStatus.FAILED, event.getStatus());
        assertEquals(1, event.getRetryCount());
        assertEquals("Maximum retries exceeded", event.getLastError());
    }

    @Test
    void shouldNotScheduleRetryWhenEventIsNotProcessing() {
        OutboxEvent event = createOutboxEvent(
                objectMapper.createObjectNode()
        );

        assertThrows(
                IllegalStateException.class,
                () -> event.scheduleRetry(event.getCreatedAt().plusSeconds(30))
        );
    }

    @Test
    void shouldNotMarkEventAsFailedWhenItIsNotProcessing() {
        OutboxEvent event = createOutboxEvent(
                objectMapper.createObjectNode()
        );

        assertThrows(
                IllegalStateException.class,
                () -> event.markAsFailed("Error")
        );
    }

    @Test
    void shouldRejectNullEventId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OutboxEvent(
                        null,
                        "ORDER",
                        UUID.randomUUID(),
                        "OrderCreated.v1",
                        objectMapper.createObjectNode()
                )
        );
    }

    @Test
    void shouldRejectNullAggregateId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OutboxEvent(
                        UUID.randomUUID(),
                        "ORDER",
                        null,
                        "OrderCreated.v1",
                        objectMapper.createObjectNode()
                )
        );
    }

    @Test
    void shouldRejectBlankAggregateType() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OutboxEvent(
                        UUID.randomUUID(),
                        " ",
                        UUID.randomUUID(),
                        "OrderCreated.v1",
                        objectMapper.createObjectNode()
                )
        );
    }

    @Test
    void shouldRejectBlankEventType() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OutboxEvent(
                        UUID.randomUUID(),
                        "ORDER",
                        UUID.randomUUID(),
                        " ",
                        objectMapper.createObjectNode()
                )
        );
    }

    @Test
    void shouldRejectNullPayload() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OutboxEvent(
                        UUID.randomUUID(),
                        "ORDER",
                        UUID.randomUUID(),
                        "OrderCreated.v1",
                        null
                )
        );
    }

    @Test
    void shouldRejectArrayPayload() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OutboxEvent(
                        UUID.randomUUID(),
                        "ORDER",
                        UUID.randomUUID(),
                        "OrderCreated.v1",
                        objectMapper.createArrayNode()
                )
        );
    }

    @Test
    void shouldRejectPrimitivePayload() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OutboxEvent(
                        UUID.randomUUID(),
                        "ORDER",
                        UUID.randomUUID(),
                        "OrderCreated.v1",
                        objectMapper.getNodeFactory().stringNode("invalid")
                )
        );
    }

    @Test
    void shouldRejectAggregateTypeExceedingMaximumLength() {
        String aggregateType = "A".repeat(101);

        assertThrows(
                IllegalArgumentException.class,
                () -> new OutboxEvent(
                        UUID.randomUUID(),
                        aggregateType,
                        UUID.randomUUID(),
                        "OrderCreated.v1",
                        objectMapper.createObjectNode()
                )
        );
    }

    @Test
    void shouldRejectEventTypeExceedingMaximumLength() {
        String eventType = "A".repeat(151);

        assertThrows(
                IllegalArgumentException.class,
                () -> new OutboxEvent(
                        UUID.randomUUID(),
                        "ORDER",
                        UUID.randomUUID(),
                        eventType,
                        objectMapper.createObjectNode()
                )
        );
    }

    @Test
    void shouldRejectNullNextAttemptAt() {
        OutboxEvent event = createOutboxEvent(
                objectMapper.createObjectNode()
        );

        event.markAsProcessing();

        assertThrows(
                IllegalArgumentException.class,
                () -> event.scheduleRetry(null)
        );
    }

    @Test
    void shouldIncrementRetryCountAcrossMultipleAttempts() {
        OutboxEvent event = createOutboxEvent(
                objectMapper.createObjectNode()
        );

        event.markAsProcessing();
        event.recordFailure("First failure");
        event.scheduleRetry(Instant.now().plusSeconds(30));

        event.markAsProcessing();
        event.recordFailure("Second failure");

        assertEquals(2, event.getRetryCount());
        assertEquals("Second failure", event.getLastError());
        assertEquals(OutboxStatus.PROCESSING, event.getStatus());
    }
}