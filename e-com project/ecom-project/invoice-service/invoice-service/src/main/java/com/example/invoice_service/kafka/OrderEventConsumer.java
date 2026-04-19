package com.example.invoice_service.kafka;

import com.example.events.OrderPlacedEvent;
import com.example.invoice_service.service.InvoiceGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class OrderEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(OrderEventConsumer.class);

    private final InvoiceGenerator invoiceGenerator;

    public OrderEventConsumer(InvoiceGenerator invoiceGenerator) {
        this.invoiceGenerator = invoiceGenerator;
    }

    @KafkaListener(
            topics = "order-placed",
            groupId = "invoice-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(OrderPlacedEvent event) throws IOException {

        log.info("Received OrderPlacedEvent: orderId={}, userId={}, amount={}",
                event.getOrderId(),
                event.getUserId(),
                event.getAmount());

            log.info("Invoice to be generated");
            invoiceGenerator.generateInvoice(event);

           // log.error("Invoice processing failed for order {}", event.getOrderId(), e);
            // swallow exception so Kafka can continue

    }
}

