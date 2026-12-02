package br.com.orderevents.order.service;

import br.com.orderevents.order.domain.Order;
import br.com.orderevents.order.domain.OrderItem;
import br.com.orderevents.order.dto.OrderResponse;
import br.com.orderevents.order.mapper.OrderMapper;
import br.com.orderevents.order.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.orderevents.order.event.OrderCreated;
import br.com.orderevents.order.event.OrderEventMapper;
import br.com.orderevents.order.outbox.OutboxEvent;
import br.com.orderevents.order.repository.OutboxEventRepository;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public OrderService(
            OrderRepository orderRepository,
            OutboxEventRepository outboxEventRepository,
            ObjectMapper objectMapper
    ) {
        this.orderRepository = orderRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public OrderResponse createOrder(UUID customerId, String currency, List<OrderItem> items) {
        Order order = new Order(customerId, currency);

        for (OrderItem item : items) {
            order.addItem(item);
        }

        Order savedOrder = orderRepository.save(order);

        OrderCreated event = OrderEventMapper.toOrderCreated(savedOrder);

        OutboxEvent outboxEvent = new OutboxEvent(
                event.eventId(),
                "ORDER",
                event.orderId(),
                "OrderCreated.v1",
                objectMapper.valueToTree(event)
        );

        outboxEventRepository.save(outboxEvent);

        return OrderMapper.toResponse(savedOrder);
    }
}