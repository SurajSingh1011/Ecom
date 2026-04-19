package com.example.invoice_service.service;

import com.example.events.OrderPlacedEvent;
import com.example.invoice_service.util.PdfInvoiceUtil;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Service
public class InvoiceGenerator {

    private static final Logger log =
            LoggerFactory.getLogger(InvoiceGenerator.class);

    private final InvoiceIdempotencyService idempotencyService;
    private final S3Uploader s3Uploader;

    public InvoiceGenerator(InvoiceIdempotencyService idempotencyService,
            S3Uploader s3Uploader)
    {
        this.idempotencyService = idempotencyService;
        this.s3Uploader = s3Uploader;
    }


    @CircuitBreaker(name = "s3Service", fallbackMethod = "fallbackInvoice")
    public void generateInvoice(OrderPlacedEvent event) throws IOException {
        log.info(">>> ENTERED InvoiceGenerator.generateInvoice()");
        String orderId = event.getOrderId();

        if (idempotencyService.isAlreadyProcessed(orderId)) {
            log.info("Invoice already exists for orderId={}, skipping", orderId);
            return;
        }
        try {
            String invoiceId = UUID.randomUUID().toString();
            log.info("Invoice generation started for "+invoiceId);
            File pdf = PdfInvoiceUtil.generateInvoicePdf(
                    invoiceId,
                    event.getOrderId(),
                    event.getUserId(),
                    event.getAmount()
            );
            log.info("Invoice generated successfully at path={}",
                    pdf.getAbsolutePath());
            String s3Key = s3Uploader.uploadInvoice(pdf, invoiceId);
            log.info("Invoice uploaded to S3 at key={}", s3Key);
            idempotencyService.markProcessed(orderId, invoiceId);
            log.info("Invoice generated and uploaded. orderId={}, s3Key={}",
                    orderId, s3Key);
        } catch (Exception e) {
            log.error("Failed to generate invoice", e);
            throw e;    // REQUIRED for retry/DLQ
        }
    }
    public void fallbackInvoice(OrderPlacedEvent event, Throwable ex) {
        log.error("S3 is down. Circuit breaker activated for orderId={}", event.getOrderId());
        throw new IllegalStateException("S3 down!!! Circuit opened");
    }

}

