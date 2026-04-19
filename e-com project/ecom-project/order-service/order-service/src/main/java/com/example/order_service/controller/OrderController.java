package com.example.order_service.controller;

import com.example.events.OrderPlacedEvent;
import com.example.order_service.kafka.OrderEventProducer;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderEventProducer producer;

    public OrderController(OrderEventProducer producer) {
        this.producer = producer;
    }

    @PostMapping
    public String placeOrder(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam("amount") Double amount) {

        String orderId = UUID.randomUUID().toString();
       // String orderId ="TEST-123";       // For testing duplicate invoices
        OrderPlacedEvent event =
                new OrderPlacedEvent(orderId, userId, amount);

        producer.publishOrderPlacedEvent(event);

        return "Order placed with id: " + orderId;
    }
}

