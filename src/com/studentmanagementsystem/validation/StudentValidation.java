package com.studentmanagementsystem.validation;

import com.studentmanagementsystem.constants.Messages.ErrorMessage;
import com.studentmanagementsystem.constants.ValidationConstants;
import com.studentmanagementsystem.exception.ValidationException;

/**
 * Validation rules for student data. Each method returns the value if it is
 * valid, otherwise throws ValidationException.
 */
public final class StudentValidation {

	private StudentValidation() {
	}

	/**
	 * Checks that the national ID is 10 digits and starts with 1 or 2.
	 */
	public static String getValidNationalId(String nationalId) {
		if (nationalId == null || nationalId.trim().isEmpty()) {
			throw new ValidationException(ErrorMessage.NATIONAL_ID_REQUIRED);
		}
		if (!nationalId.matches(ValidationConstants.NATIONAL_ID_PATTERN)) {
			throw new ValidationException(ErrorMessage.NATIONAL_ID_INVALID);
		}
		return nationalId;
	}

	/**
	 * Checks that the name is not empty.
	 */
	public static String getValidName(String name) {
		if (name != null && !(name.trim().isEmpty())) {
			return name;
		}
		throw new ValidationException(ErrorMessage.STUDENT_NAME_REQUIRED);
	}

	/**
	 * Checks that the age is at least the minimum age.
	 */
	public static int getValidAge(int age) {
		if (age >= ValidationConstants.MIN_AGE) {
			return age;
		}
		throw new ValidationException(ErrorMessage.INVALID_AGE);
	}

	/**
	 * Checks that the grade is between the minimum and maximum grade.
	 */
	public static double getValidGrade(double grade) {
		if (grade >= ValidationConstants.MIN_GRADE && grade <= ValidationConstants.MAX_GRADE) {
			return grade;
		}
		throw new ValidationException(ErrorMessage.INVALID_GRADE);
	}
}
