package com.studentmanagmentsystem.validation;

import com.studentmanagmentsystem.constants.ErrorMessage;

public class StudentValidation {

	public static String getValidNationalId(String nationalId) {
		if (nationalId == null || nationalId.trim().isEmpty()) {
			throw new IllegalArgumentException(ErrorMessage.INVALID_INPUT);
		}
		if (nationalId.length() != 10) {
			throw new IllegalArgumentException(ErrorMessage.INVALID_INPUT);
		}
		if (!nationalId.matches("[12][0-9]{9}")) {
			if (!nationalId.matches("[12].*")) {
				throw new IllegalArgumentException(ErrorMessage.INVALID_INPUT);
			}
			throw new IllegalArgumentException(ErrorMessage.INVALID_INPUT);
		}
		return nationalId;
	}

	public static String getValidName(String name) {
		if (name != null && !(name.trim().isEmpty())) {
			return name;
		}
		throw new IllegalArgumentException(ErrorMessage.INVALID_INPUT);
	}

	public static int getValidAge(int age) {
		if (age > 0) {
			return age;
		}
		throw new IllegalArgumentException(ErrorMessage.INVALID_INPUT);
	}

	public static double getValidGrade(double grade) {
		if (grade >= 0 && grade <= 100) {
			return grade;
		}
		throw new IllegalArgumentException(ErrorMessage.INVALID_INPUT);
	}
}
