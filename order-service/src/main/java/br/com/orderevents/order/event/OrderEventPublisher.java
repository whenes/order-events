package br.com.orderevents.order.event;

import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;

public interface OrderEventPublisher {

    CompletableFuture<SendResult<String, OrderCreated>> publish(
            OrderCreated event
    );
}