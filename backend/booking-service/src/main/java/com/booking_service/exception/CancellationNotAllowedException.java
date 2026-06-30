package com.booking_service.exception;

public class CancellationNotAllowedException extends RuntimeException {
    public CancellationNotAllowedException() {
        super("Cannot cancel within 3 days of travel");
    }
}