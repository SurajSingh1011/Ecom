package com.example.invoice_service.repository;

import com.example.invoice_service.entity.FailedEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FailedEventRepository extends JpaRepository<FailedEvent, String> {

    Optional<FailedEvent> findByOrderId(String orderId);
}

