package com.booking_service.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long travelId;

    private String userId;

    private LocalDate bookingDate;

    @Enumerated(EnumType.STRING)
    private BookingStatus status; // ✅ ENUM instead of String
}