package com.feedback_service.exception;

public class UnauthorizedFeedbackException extends RuntimeException {
    public UnauthorizedFeedbackException() {
        super("You are not allowed to perform this action.");
    }
}