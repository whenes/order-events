package br.com.orderevents.order.controller;

import br.com.orderevents.order.domain.OrderItem;
import br.com.orderevents.order.dto.CreateOrderRequest;
import br.com.orderevents.order.dto.OrderResponse;
import br.com.orderevents.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {

        List<OrderItem> items = request.items()
                .stream()
                .map(item -> new OrderItem(
                        item.productId(),
                        item.productName(),
                        item.quantity(),
                        item.unitPrice()
                ))
                .toList();

        OrderResponse response = orderService.createOrder(
                request.customerId(),
                request.currency(),
                items
        );

        URI location = URI.create("/api/orders/" + response.id());

        return ResponseEntity
                .created(location)
                .body(response);
    }
}