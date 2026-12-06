package com.ems.exception;

/**
 * Base runtime application exception for validation and business rule errors.
 */
public class AppException extends RuntimeException {

    public AppException(String message) {
        super(message);
    }

    public AppException(String message, Throwable cause) {
        super(message, cause);
    }
}
