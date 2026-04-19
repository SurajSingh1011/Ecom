package com.example.invoice_service.service;

import com.example.events.OrderPlacedEvent;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class FailedEventStore {

    private final Map<String, OrderPlacedEvent> failedEvents =
            new ConcurrentHashMap<>();

    public void save(OrderPlacedEvent event) {
        failedEvents.put(event.getOrderId(), event);
    }

    public OrderPlacedEvent get(String orderId) {
        return failedEvents.get(orderId);
    }

    public void remove(String orderId) {
        failedEvents.remove(orderId);
    }
}

