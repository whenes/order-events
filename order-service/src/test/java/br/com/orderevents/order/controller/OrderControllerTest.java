package br.com.orderevents.order.controller;

import br.com.orderevents.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository orderRepository;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
    }

    @Test
    void shouldCreateOrderSuccessfully() throws Exception {

        String request = """
                {
                    "customerId": "550e8400-e29b-41d4-a716-446655440000",
                    "currency": "BRL",
                    "items": [
                        {
                            "productId": "550e8400-e29b-41d4-a716-446655440001",
                            "productName": "Notebook",
                            "quantity": 2,
                            "unitPrice": 350000
                        },
                        {
                            "productId": "550e8400-e29b-41d4-a716-446655440002",
                            "productName": "Mouse",
                            "quantity": 1,
                            "unitPrice": 15000
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.customerId",
                        is("550e8400-e29b-41d4-a716-446655440000")))
                .andExpect(jsonPath("$.status", is("CREATED")))
                .andExpect(jsonPath("$.currency", is("BRL")))
                .andExpect(jsonPath("$.totalAmount", is(715000)))
                .andExpect(jsonPath("$.items", hasSize(2)));
    }

    @Test
    void shouldRejectOrderWithInvalidItemQuantity() throws Exception {

        String request = """
                {
                    "customerId": "550e8400-e29b-41d4-a716-446655440000",
                    "currency": "BRL",
                    "items": [
                        {
                            "productId": "550e8400-e29b-41d4-a716-446655440001",
                            "productName": "Notebook",
                            "quantity": 0,
                            "unitPrice": 350000
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title", is("Validation failed")))
                .andExpect(jsonPath("$.errors", hasSize(greaterThan(0))));
    }

    @Test
    void shouldRejectOrderWithoutItems() throws Exception {

        String request = """
                {
                    "customerId": "550e8400-e29b-41d4-a716-446655440000",
                    "currency": "BRL",
                    "items": []
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title", is("Validation failed")));
    }
}