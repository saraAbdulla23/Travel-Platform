package com.booking_service.model;

import lombok.*;
import org.springframework.data.neo4j.core.schema.*;

@Node("Booking")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingNode {

    @Id
    @GeneratedValue
    private Long id;

    private Long bookingId;

    private Long travelId;

    private String notes;
}