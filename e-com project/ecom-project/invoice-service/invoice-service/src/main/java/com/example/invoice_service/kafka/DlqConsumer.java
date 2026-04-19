package com.example.invoice_service.kafka;

import com.example.events.OrderPlacedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import com.example.invoice_service.service.FailedEventStore;

@Component
public class DlqConsumer {

    private final FailedEventStore store;

    public DlqConsumer(FailedEventStore store) {
        this.store = store;
    }

    @KafkaListener(
            topics = "order-placed-dlq",
            groupId = "invoice-dlq-group"
    )
    public void handleDlq(OrderPlacedEvent event) {

        System.out.println("🔥 DLQ MESSAGE STORED 🔥");

        store.save(event);
    }
}


