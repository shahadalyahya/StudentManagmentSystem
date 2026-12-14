package com.studentmanagementsystem.constants;

/**
 * All messages shown to the user, grouped by type.
 */
public final class Messages {

	private Messages() {
	}

	/**
	 * Messages shown when an operation fails or the input is invalid.
	 */
	public static final class ErrorMessage {

		private ErrorMessage() {
		}

		// File Errors
		public static final String FILE_ERROR = "Unable to read or write the students file";

		// Database Errors
		public static final String DATABASE_ERROR = "Database operation failed";

		public static final String DATABASE_CONNECTION_ERROR = "Database connection failed";

		// Data Errors
		public static final String DATA_NOT_FOUND = "Requested data was not found";

		public static final String DATA_INSERT_ERROR = "Failed to insert data";

		public static final String DATA_UPDATE_ERROR = "Failed to update data";

		public static final String DATA_DELETE_ERROR = "Failed to delete data";

		// General Errors
		public static final String INVALID_INPUT = "Invalid input";

		public static final String INVALID_NUMBER = "Please enter a valid number";

		public static final String UNEXPECTED_ERROR = "An unexpected error occurred";

		public static final String CONFIG_ERROR = "Configuration loading failed";

		public static final String DATA_ALREADY_EXISTS = "Data already exists";

		public static final String FILE_OPERATION_ERROR = "File operation failed";

		// Student Validation Errors
		public static final String NATIONAL_ID_REQUIRED = "National ID is required";

		public static final String NATIONAL_ID_INVALID = "National ID must contain exactly 10 digits and start with 1 or 2";

		public static final String STUDENT_NAME_REQUIRED = "Student name is required";

		public static final String INVALID_AGE = "Age must be greater than zero";

		public static final String INVALID_GRADE = "Grade must be between 0 and 100";

		// Course Validation Errors
		public static final String COURSE_CODE_REQUIRED = "Course code is required";

		public static final String COURSE_NAME_REQUIRED = "Course name is required";
	}

	/**
	 * Messages shown when an operation completes.
	 */
	public static final class SuccessMessage {

		private SuccessMessage() {
		}

		// Student Messages
		public static final String STUDENT_ADDED = "Student added successfully!";

		public static final String STUDENT_SAVED_TO_FILE = "Database is not available. Student saved to the backup file";

		public static final String STUDENT_UPDATED = "Student updated successfully!";

		public static final String STUDENT_DELETED = "Student deleted successfully!";

		public static final String DELETE_CANCELLED = "Delete operation cancelled";

		// Course Messages
		public static final String COURSE_ADDED = "Course added successfully!";

		public static final String COURSE_UPDATED = "Course updated successfully!";

		public static final String COURSE_DELETED = "Course deleted successfully!";
	}

	/**
	 * Texts shown before reading input from the user.
	 */
	public static final class Prompt {

		private Prompt() {
		}

		public static final String MENU_CHOICE = "\nEnter your choice: ";

		public static final String DELETE_CONFIRMATION = "\nAre you sure you want to delete this student? (Y/N): ";

		// Student Prompts
		public static final String NATIONAL_ID = "Enter National ID: ";

		public static final String STUDENT_NAME = "Enter student name: ";

		public static final String STUDENT_AGE = "Enter student age: ";

		public static final String STUDENT_GRADE = "Enter student grade: ";

		// Course Prompts
		public static final String COURSE_CODE = "Enter Course Code: ";

		public static final String COURSE_NAME = "Enter Course Name: ";
	}
}
