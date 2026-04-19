package com.example.invoice_service.service;

import com.example.events.OrderPlacedEvent;
import com.example.invoice_service.entity.FailedEvent;
import com.example.invoice_service.repository.FailedEventRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class DlqListenerService {

    private final FailedEventRepository repository;

    public DlqListenerService(FailedEventRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(topics = "order-placed-dlq", groupId = "invoice-dlq-group")
    public void consumeDlq(OrderPlacedEvent event) {

        System.out.println("DLQ message received for orderId=" + event.getOrderId());

        Optional<FailedEvent> optional = repository.findByOrderId(event.getOrderId());

        if (!optional.isPresent()) {
            FailedEvent failed = new FailedEvent();
            failed.setOrderId(event.getOrderId());
            failed.setUserId(event.getUserId());
            failed.setAmount(event.getAmount());
            failed.setStatus("FAILED");

            repository.save(failed);
        }
    }
}

