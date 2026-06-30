package com.booking_service.controller;

import com.booking_service.dto.BookingDTO;
import com.booking_service.dto.PaymentRequestDTO;
import com.booking_service.service.BookingService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    // ================= USER ACTIONS =================

    @PostMapping("/subscribe/{travelId}")
    public ResponseEntity<BookingDTO> subscribe(
            @PathVariable Long travelId,
            @RequestBody PaymentRequestDTO request
    ) {
        return ResponseEntity.ok(
                service.subscribe(travelId, request.getProvider())
        );
    }

    @DeleteMapping("/unsubscribe/{bookingId}")
    public ResponseEntity<String> unsubscribe(@PathVariable Long bookingId) {
        service.unsubscribe(bookingId);
        return ResponseEntity.ok("Cancelled successfully");
    }

    @GetMapping("/active")
    public ResponseEntity<List<BookingDTO>> active() {
        return ResponseEntity.ok(service.getActiveBookings());
    }

    @GetMapping("/past")
    public ResponseEntity<List<BookingDTO>> past() {
        return ResponseEntity.ok(service.getPastBookings());
    }

    @GetMapping
    public ResponseEntity<List<BookingDTO>> all() {
        return ResponseEntity.ok(service.getAllBookings());
    }

    @PutMapping("/{bookingId}/confirm-payment")
    public ResponseEntity<String> confirmPayment(@PathVariable Long bookingId) {
        service.confirmPayment(bookingId);
        return ResponseEntity.ok("Payment confirmed & booking activated");
    }

    @GetMapping("/validate")
    public ResponseEntity<Boolean> validateBooking(
            @RequestParam String userId,
            @RequestParam Long travelId
    ) {
        return ResponseEntity.ok(service.isUserAllowed(userId, travelId));
    }

    // ================= INTERNAL ANALYTICS =================

    @GetMapping("/internal/revenue-map")
    public ResponseEntity<Map<Long, Double>> revenueMap() {
        return ResponseEntity.ok(service.getRevenuePerTravel());
    }

    @GetMapping("/internal/count-map")
    public ResponseEntity<Map<Long, Integer>> countMap() {
        return ResponseEntity.ok(service.getBookingCountPerTravel());
    }

    @GetMapping("/internal/income-map")
public ResponseEntity<Map<Long, Double>> incomeMap() {
    return ResponseEntity.ok(service.getIncomePerTravel());
}

    @GetMapping("/internal/income/month")
    public ResponseEntity<List<Map<String, Object>>> incomeByMonth(
            @RequestParam String month) {
        return ResponseEntity.ok(service.getMonthlyIncome(month));
    }
}