package br.com.orderevents.order.service;

import br.com.orderevents.order.domain.Order;
import br.com.orderevents.order.domain.OrderItem;
import br.com.orderevents.order.dto.OrderResponse;
import br.com.orderevents.order.mapper.OrderMapper;
import br.com.orderevents.order.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderResponse createOrder(UUID customerId, String currency, List<OrderItem> items) {
        Order order = new Order(customerId, currency);

        for (OrderItem item : items) {
            order.addItem(item);
        }

        Order savedOrder = orderRepository.save(order);

        return OrderMapper.toResponse(savedOrder);
    }
}