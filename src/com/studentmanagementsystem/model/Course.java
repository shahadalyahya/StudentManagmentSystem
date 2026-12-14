package com.studentmanagementsystem.model;

import java.util.Objects;

/**
 * A course identified by its unique course code.
 */
public class Course {

	private final String courseCode;
	private String courseName;

	public Course(String courseCode, String courseName) {
		this.courseCode = courseCode;
		this.courseName = courseName;
	}

	public String getCourseCode() {
		return courseCode;
	}

	public String getCourseName() {
		return courseName;
	}

	public void setCourseName(String courseName) {
		this.courseName = courseName;
	}

	/**
	 * Two courses are equal when they have the same course code.
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}

		if (obj == null || getClass() != obj.getClass()) {
			return false;
		}

		Course other = (Course) obj;

		return Objects.equals(courseCode, other.courseCode);
	}

	@Override
	public int hashCode() {
		return Objects.hash(courseCode);
	}
}
