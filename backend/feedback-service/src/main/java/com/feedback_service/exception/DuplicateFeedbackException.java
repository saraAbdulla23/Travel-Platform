package com.feedback_service.exception;

public class DuplicateFeedbackException extends RuntimeException {
    public DuplicateFeedbackException() {
        super("You have already submitted feedback for this travel.");
    }
}