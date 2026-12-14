package com.studentmanagementsystem.exception;

/**
 * Exception thrown when reading or writing the data storage (database or file) fails
 */
public class DataAccessException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * @param message the error message shown to the user
	 * @param cause   the original exception
	 */
	public DataAccessException(String message, Throwable cause) {
		super(message, cause);
	}
}
