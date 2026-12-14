package com.studentmanagementsystem.validation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagementsystem.constants.Messages.ErrorMessage;
import com.studentmanagementsystem.model.Course;

public class CourseValidation {

	private static final Logger logger = LogManager.getLogger(CourseValidation.class);

	public static void validateCourse(Course course) {

		if (course == null) {
			logger.warn("Course validation failed: Course is null");
			throw new IllegalArgumentException(ErrorMessage.INVALID_INPUT);
		}

		validateCourseCode(course.getCourseCode());

		if (course.getCourseName() == null || course.getCourseName().trim().isEmpty()) {

			logger.warn("Course validation failed: Course name is empty. Code: {}", course.getCourseCode());

			throw new IllegalArgumentException(ErrorMessage.INVALID_INPUT);
		}
	}

	public static void validateCourseCode(String courseCode) {

		if (courseCode == null || courseCode.trim().isEmpty()) {
			logger.warn("Course code validation failed: Code is null or empty");
			throw new IllegalArgumentException(ErrorMessage.INVALID_INPUT);
		}
	}
}
