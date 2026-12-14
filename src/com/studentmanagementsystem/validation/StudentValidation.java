package com.studentmanagementsystem.validation;

import com.studentmanagementsystem.constants.Messages.ErrorMessage;
import com.studentmanagementsystem.constants.ValidationConstants;
import com.studentmanagementsystem.exception.StudentValidationException;

public class StudentValidation {

	public static String getValidNationalId(String nationalId) {
		if (nationalId == null || nationalId.trim().isEmpty()) {
			throw new StudentValidationException(ErrorMessage.NATIONAL_ID_REQUIRED);
		}
		if (nationalId.length() != 10) {
			throw new StudentValidationException(ErrorMessage.NATIONAL_ID_INVALID);
		}
		if (!nationalId.matches(ValidationConstants.NATIONAL_ID_PATTERN)) {
			if (!nationalId.matches("[12].*")) {
				throw new StudentValidationException(ErrorMessage.NATIONAL_ID_INVALID);
			}
			throw new StudentValidationException(ErrorMessage.NATIONAL_ID_INVALID);
		}
		return nationalId;
	}

	public static String getValidName(String name) {
		if (name != null && !(name.trim().isEmpty())) {
			return name;
		}
		throw new StudentValidationException(ErrorMessage.STUDENT_NAME_REQUIRED);
	}

	public static int getValidAge(int age) {
		if (age >= ValidationConstants.MIN_AGE) {
			return age;
		}
		throw new StudentValidationException(ErrorMessage.INVALID_AGE);
	}

	public static double getValidGrade(double grade) {
		if (grade >= ValidationConstants.MIN_GRADE && grade <= ValidationConstants.MAX_GRADE) {
			return grade;
		}
		throw new StudentValidationException(ErrorMessage.INVALID_GRADE);
	}
}
