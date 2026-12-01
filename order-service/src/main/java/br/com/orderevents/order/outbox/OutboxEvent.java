package br.com.orderevents.order.outbox;

import tools.jackson.databind.JsonNode;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_events")
public class OutboxEvent {

    @Id
    private UUID id;

    @Column(name = "aggregate_type", nullable = false, length = 100)
    private String aggregateType;

    @Column(name = "aggregate_id", nullable = false)
    private UUID aggregateId;

    @Column(name = "event_type", nullable = false, length = 150)
    private String eventType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", nullable = false, columnDefinition = "jsonb")
    private JsonNode payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OutboxStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount;

    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    @Column(name = "last_error", columnDefinition = "text")
    private String lastError;

    protected OutboxEvent() {
    }

    public OutboxEvent(
            UUID id,
            String aggregateType,
            UUID aggregateId,
            String eventType,
            JsonNode payload
    ) {
        this.id = id;
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.payload = payload == null ? null : payload.deepCopy();

        validateRequiredFields();

        this.status = OutboxStatus.PENDING;
        this.createdAt = Instant.now();
        this.retryCount = 0;
        this.nextAttemptAt = this.createdAt;
    }

    private void validateRequiredFields() {
        if (id == null) {
            throw new IllegalArgumentException("Event ID is required");
        }

        if (aggregateType == null || aggregateType.isBlank()) {
            throw new IllegalArgumentException("Aggregate type is required");
        }

        if (aggregateId == null) {
            throw new IllegalArgumentException("Aggregate ID is required");
        }

        if (eventType == null || eventType.isBlank()) {
            throw new IllegalArgumentException("Event type is required");
        }

        if (payload == null || !payload.isObject()) {
            throw new IllegalArgumentException(
                    "Payload must be a valid JSON object"
            );
        }

        if (aggregateType.length() > 100) {
            throw new IllegalArgumentException("Aggregate type exceeds 100 characters");
        }

        if (eventType.length() > 150) {
            throw new IllegalArgumentException("Event type exceeds 150 characters");
        }
    }

    public void markAsProcessing() {
        if (status != OutboxStatus.PENDING) {
            throw new IllegalStateException(
                    "Only PENDING events can be processed"
            );
        }

        this.status = OutboxStatus.PROCESSING;
    }

    public void markAsPublished() {
        if (status != OutboxStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Only PROCESSING events can be published"
            );
        }

        this.status = OutboxStatus.PUBLISHED;
        this.publishedAt = Instant.now();
        this.lastError = null;
    }

    public void recordFailure(String errorMessage) {
        if (status != OutboxStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Only PROCESSING events can register failures"
            );
        }

        this.retryCount++;
        this.lastError = errorMessage;
    }

    public void markAsFailed(String errorMessage) {
        if (status != OutboxStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Only PROCESSING events can be marked as FAILED"
            );
        }

        this.status = OutboxStatus.FAILED;
        this.lastError = errorMessage;
    }

    public void scheduleRetry(Instant nextAttemptAt) {
        if (status != OutboxStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Only PROCESSING events can schedule retries"
            );
        }

        if (nextAttemptAt == null) {
            throw new IllegalArgumentException("Next attempt time is required");
        }

        this.status = OutboxStatus.PENDING;
        this.nextAttemptAt = nextAttemptAt;
    }

    public UUID getId() {
        return id;
    }

    public String getAggregateType() {
        return aggregateType;
    }

    public UUID getAggregateId() {
        return aggregateId;
    }

    public String getEventType() {
        return eventType;
    }

    public JsonNode getPayload() {
        return payload.deepCopy();
    }

    public OutboxStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public Integer getRetryCount() {
        return retryCount;
    }

    public Instant getNextAttemptAt() {
        return nextAttemptAt;
    }

    public String getLastError() {
        return lastError;
    }
}