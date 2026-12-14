package com.studentmanagementsystem.exception;
/**
 * Exception thrown when student validation fails
 */
public class StudentValidationException extends RuntimeException {

    /**
     * Constructs a StudentValidationException with the specified message
     *
     * @param message the validation error message
     */
    public StudentValidationException(String message) {
        super(message);
    }
}