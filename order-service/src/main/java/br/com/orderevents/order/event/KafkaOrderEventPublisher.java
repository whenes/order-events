package br.com.orderevents.order.event;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class KafkaOrderEventPublisher implements OrderEventPublisher {

    private static final String TOPIC = "order.created";

    private final KafkaTemplate<String, OrderCreated> kafkaTemplate;

    public KafkaOrderEventPublisher(
            KafkaTemplate<String, OrderCreated> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public CompletableFuture<SendResult<String, OrderCreated>> publish(
            OrderCreated event) {

        return kafkaTemplate.send(
                TOPIC,
                event.orderId().toString(),
                event
        );
    }
}