package com.payment_service.controller;

import com.payment_service.dto.PaymentRequestDTO;
import com.payment_service.dto.PaymentResponseDTO;
import com.payment_service.service.PaymentOrchestratorService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentOrchestratorService service;

    public PaymentController(PaymentOrchestratorService service) {
        this.service = service;
    }

    @PostMapping
    public PaymentResponseDTO create(@RequestBody PaymentRequestDTO dto) throws Exception {
        return service.createPayment(dto);
    }
}