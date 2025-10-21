package com.eventdriven.log.common.exception;

/**
 * Validasyon hataları için özel exception
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}

