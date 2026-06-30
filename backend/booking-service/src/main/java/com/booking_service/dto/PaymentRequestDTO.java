package com.booking_service.dto;

import lombok.Data;

@Data
public class PaymentRequestDTO {
    private Long bookingId;
    private Double amount;
    private String currency;
    private String provider; // PAYPAL / STRIPE
}