package com.studentmanagementsystem.constants;

/**
 * Holds the business rule values used in validation and grading.
 */
public final class ValidationConstants {

	private ValidationConstants() {
	}

	// 10 digits starting with 1 or 2
	public static final String NATIONAL_ID_PATTERN = "[12][0-9]{9}";

	public static final int MIN_AGE = 1;

	public static final double MIN_GRADE = 0;

	public static final double MAX_GRADE = 100;

	public static final double EXCELLENT_GRADE = 90;

	public static final double VERY_GOOD_GRADE = 80;

	public static final double GOOD_GRADE = 70;

	public static final double PASS_GRADE = 60;
}
