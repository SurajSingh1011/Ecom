package com.example.invoice_service.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class InvoiceIdempotencyService {

    private final StringRedisTemplate redisTemplate;

    public InvoiceIdempotencyService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private String key(String orderId) {
        return "invoice:processed:" + orderId;
    }

    public boolean isAlreadyProcessed(String orderId) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key(orderId)));
    }

    public void markProcessed(String orderId, String invoiceId) {
        redisTemplate.opsForValue().set(
                key(orderId),
                invoiceId,
                Duration.ofDays(7)   // TTL (production-friendly)
        );
    }
}

