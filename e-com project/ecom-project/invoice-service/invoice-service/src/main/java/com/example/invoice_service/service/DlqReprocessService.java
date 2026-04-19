package com.example.invoice_service.service;

import com.example.events.OrderPlacedEvent;
import com.example.invoice_service.entity.FailedEvent;
import com.example.invoice_service.repository.FailedEventRepository;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class DlqReprocessService {

    private final FailedEventRepository repository;
    private final InvoiceGenerator invoiceGenerator;

    public DlqReprocessService(FailedEventRepository repository,
                               InvoiceGenerator invoiceGenerator) {
        this.repository = repository;
        this.invoiceGenerator = invoiceGenerator;
    }

    public String reprocess(String orderId) throws IOException {

        FailedEvent failedEvent = repository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("No failed event found"));

        if ("REPROCESSED".equals(failedEvent.getStatus())) {
            return "Already reprocessed";
        }

        // 🔥 Recreate original event
        OrderPlacedEvent event = new OrderPlacedEvent(
                failedEvent.getOrderId(),
                failedEvent.getUserId(),
                failedEvent.getAmount()
        );

        invoiceGenerator.generateInvoice(event);

        failedEvent.setStatus("REPROCESSED");
        repository.save(failedEvent);

        return "Reprocessed successfully";
    }
}
