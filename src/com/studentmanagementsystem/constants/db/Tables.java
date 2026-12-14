package com.studentmanagementsystem.constants.db;

public class Tables {

	private Tables() {
	}

	public static class Students {

		private Students() {
		}

		public static final String TABLE_NAME = "Students";
		public static final String NATIONAL_ID = "nationalId";
		public static final String NAME = "studentName";
		public static final String AGE = "age";
		public static final String GRADE = "grade";
	}

	public static class Courses {

		private Courses() {
		}

		public static final String TABLE_NAME = "Courses";
		public static final String COURSE_CODE = "courseCode";
		public static final String COURSE_NAME = "courseName";
	}
	

	public static class Enrollment {

	    private Enrollment() {
	    }

	    public static final String TABLE_NAME = "Enrollments";
	    public static final String NATIONAL_ID = "nationalId";
	    public static final String COURSE_CODE = "courseCode";

	}
}