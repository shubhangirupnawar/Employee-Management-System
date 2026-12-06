package com.practice;

/**
 * Demonstrates custom checked exceptions, validation, and try-with-resources.
 */
public final class ExceptionDemo {

    public static class InvalidAgeException extends Exception {
        public InvalidAgeException(String message) {
            super(message);
        }
    }

    private ExceptionDemo() {
    }

    public static void validateEmployeeAge(int age) throws InvalidAgeException {
        if (age < 18 || age > 70) {
            throw new InvalidAgeException("Employee age must be between 18 and 70, got: " + age);
        }
    }
}
