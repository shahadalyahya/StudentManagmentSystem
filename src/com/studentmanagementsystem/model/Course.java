package com.studentmanagementsystem.model;

import java.util.Objects;

public class Course {

	private String courseCode;
	private String courseName;

	public Course(String courseCode, String courseName) {
		this.courseCode = courseCode;
		this.courseName = courseName;
	}

	public String getCourseCode() {
		return courseCode;
	}

	public void setCourseCode(String courseCode) {
		this.courseCode = courseCode;
	}

	public String getCourseName() {
		return courseName;
	}

	public void setCourseName(String courseName) {
		this.courseName = courseName;
	}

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
