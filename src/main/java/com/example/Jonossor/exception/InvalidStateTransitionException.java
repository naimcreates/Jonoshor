package com.example.Jonossor.exception;

// Illegal verification workflow transition; mapped to HTTP 409.
public class InvalidStateTransitionException extends RuntimeException {
    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
