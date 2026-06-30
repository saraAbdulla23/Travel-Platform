package com.booking_service.config;

import com.booking_service.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BookingScheduler {

    private final BookingService bookingService;

    @Scheduled(cron = "0 0 2 * * ?")
    public void autoCompleteTrips() {
        bookingService.markCompletedBookings();
    }
}