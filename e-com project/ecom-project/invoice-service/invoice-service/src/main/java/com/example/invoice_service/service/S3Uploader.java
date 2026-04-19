package com.example.invoice_service.service;

import com.example.events.OrderPlacedEvent;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.File;

@Service
@Slf4j
public class S3Uploader {

    private final S3Client s3Client;
    private final String bucketName;

    public S3Uploader(
            @Value("${aws.s3.bucket-name}") String bucketName,
            @Value("${aws.s3.region}") String region
    ) {
        this.bucketName = bucketName;
        this.s3Client = S3Client.builder()
                .region(Region.of(region))
                .build();
    }

    @CircuitBreaker(name = "s3Service", fallbackMethod = "s3Fallback")
    public String uploadInvoice(File file, String invoiceId) {

        String key = "invoices/" + invoiceId + ".pdf";

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType("application/pdf")
                .build();

        s3Client.putObject(request, file.toPath());

        return key;
    }
    public void s3Fallback(String filePath,
                           OrderPlacedEvent event,
                           Throwable ex) {

        log.error("Circuit breaker activated for orderId={}", event.getOrderId());

        throw new IllegalStateException("S3 down");
    }

}
