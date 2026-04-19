package com.example.invoice_service.controller;

import com.example.invoice_service.entity.FailedEvent;
import com.example.invoice_service.repository.FailedEventRepository;
import com.example.invoice_service.service.DlqReprocessService;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/invoice")
public class AdminController {

    private final DlqReprocessService service;
    private final FailedEventRepository repository;

    public AdminController(DlqReprocessService service, FailedEventRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @PostMapping("/admin/reprocess/{orderId}")
    public String reprocess(@PathVariable("orderId") String orderId) throws IOException {
        return service.reprocess(orderId);
    }
    @GetMapping("/failed")
    public List<FailedEvent> getFailedEvents() {
        return repository.findAll();
    }

}

