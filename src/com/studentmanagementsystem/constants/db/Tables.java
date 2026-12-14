package com.studentmanagementsystem.constants.db;

/**
 * Database table and column names, so the SQL queries do not repeat them as text.
 */
public final class Tables {

	private Tables() {
	}

	/**
	 * Columns of the Students table.
	 */
	public static final class Students {

		private Students() {
		}

		public static final String TABLE_NAME = "Students";
		public static final String NATIONAL_ID = "nationalId";
		public static final String NAME = "studentName";
		public static final String AGE = "age";
		public static final String GRADE = "grade";
	}

	/**
	 * Columns of the Courses table.
	 */
	public static final class Courses {

		private Courses() {
		}

		public static final String TABLE_NAME = "Courses";
		public static final String COURSE_CODE = "courseCode";
		public static final String COURSE_NAME = "courseName";
	}

	/**
	 * Columns of the Enrollments table that links students to courses.
	 */
	public static final class Enrollments {

		private Enrollments() {
		}

		public static final String TABLE_NAME = "Enrollments";
		public static final String NATIONAL_ID = "nationalId";
		public static final String COURSE_CODE = "courseCode";
	}
}
