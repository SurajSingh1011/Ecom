package com.example.events;

public class OrderPlacedEvent {

    private String orderId;
    private String userId;
    private Double amount;

    // REQUIRED for Jackson / Kafka
    public OrderPlacedEvent() {
    }

    // CONVENIENCE constructor for producer
    public OrderPlacedEvent(String orderId, String userId, Double amount) {
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getUserId() {
        return userId;
    }

    public Double getAmount() {
        return amount;
    }
}
