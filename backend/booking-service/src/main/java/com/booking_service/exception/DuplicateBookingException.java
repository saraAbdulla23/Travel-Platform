package com.booking_service.exception;

public class DuplicateBookingException extends RuntimeException {
    public DuplicateBookingException() {
        super("You already booked this travel");
    }
}