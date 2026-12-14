package com.studentmanagementsystem.exception;

/**
 * Exception thrown when the user input breaks a business rule
 */
public class ValidationException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * @param message the validation error message shown to the user
	 */
	public ValidationException(String message) {
		super(message);
	}
}
