package com.booking_service.dto;

import lombok.Data;

@Data
public class PaymentResponseDTO {
    private String approvalUrl; // PayPal redirect
    private String paymentId;
}