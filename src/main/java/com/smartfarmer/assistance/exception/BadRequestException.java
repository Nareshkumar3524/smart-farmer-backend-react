package com.smartfarmer.assistance.exception;

/**
 * Thrown when request validation fails or business rules are violated.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
