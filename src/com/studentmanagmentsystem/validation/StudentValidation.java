package com.studentmanagmentsystem.validation;



public class StudentValidation {
	
	public static String getValidNationalId(String nationalId) {

		if (nationalId == null || nationalId.trim().isEmpty()) {
			throw new IllegalArgumentException("National ID cannot be empty");
		}

		if (nationalId.length() != 10) {
			throw new IllegalArgumentException("National ID must contain exactly 10 digits");
		}

		if (!nationalId.matches("[12][0-9]{9}")) {

			if (!nationalId.matches("[12].*")) {
				throw new IllegalArgumentException("National ID must start with 1 or 2");
			}

			throw new IllegalArgumentException("National ID must contain digits only");
		}

		return nationalId;
	}
	
	
	public static String getValidName(String name) {
		if(name != null && !(name.trim().isEmpty())) {
			return name;
		}
		throw new IllegalArgumentException("Name cannot be empty");
	}
	
	
	public static int getValidAge(int age) {
		if(age > 0) {
			return age;
		}
		
		throw new IllegalArgumentException("Age must be greater than zero");
	}
	
	
	public static double getValidGrade(double grade) {
		if(grade >= 0 && grade<= 100) {
			return grade;
		}
		
		throw new IllegalArgumentException("Grade must be between 0 and 100");
	}
	
	

}
