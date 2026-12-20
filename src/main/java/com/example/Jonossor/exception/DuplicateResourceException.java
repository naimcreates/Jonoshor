package com.example.Jonossor.exception;

// Duplicate unique resource (e.g. source URL, open report); mapped to HTTP 409.
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
