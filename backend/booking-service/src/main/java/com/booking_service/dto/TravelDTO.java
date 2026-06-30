package com.booking_service.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class TravelDTO {
    private Long id;
    private LocalDate startDate;
    private LocalDate endDate;
    private double price; // ✅ IMPORTANT
    // ✅ ADD THIS (CRITICAL)
    private String userId; // manager / creator
}