package com.booking_service.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class BookingDTO {

    private Long id;
    private Long travelId;
    private LocalDate bookingDate;
    private String status;

    private String approvalUrl; // ✅ add this
}