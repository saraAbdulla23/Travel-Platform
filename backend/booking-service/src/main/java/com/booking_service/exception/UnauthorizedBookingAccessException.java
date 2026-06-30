package com.booking_service.exception;

public class UnauthorizedBookingAccessException extends RuntimeException {
    public UnauthorizedBookingAccessException() {
        super("You are not allowed to access this booking");
    }
}