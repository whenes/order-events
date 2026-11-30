package br.com.orderevents.order.repository;

import br.com.orderevents.order.domain.Order;
import br.com.orderevents.order.domain.OrderItem;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import jakarta.persistence.EntityManager;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldPersistOrderWithItems() {
        Order order = new Order(UUID.randomUUID(), "BRL");

        order.addItem(new OrderItem(
                UUID.randomUUID(), "Notebook", 2, 350000L
        ));

        order.addItem(new OrderItem(
                UUID.randomUUID(), "Mouse", 1, 15000L
        ));

        Order savedOrder = orderRepository.saveAndFlush(order);

        entityManager.clear();

        Order foundOrder = orderRepository.findById(savedOrder.getId())
                .orElseThrow();

        assertEquals(2, foundOrder.getItems().size());
        assertEquals(715000L, foundOrder.getTotalAmount());
    }
}