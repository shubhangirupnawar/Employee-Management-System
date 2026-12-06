package com.ems.exception;

/**
 * Exception thrown when a JDBC or database operation fails.
 */
public class DatabaseException extends AppException {

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
