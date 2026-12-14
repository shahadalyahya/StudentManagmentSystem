package com.studentmanagementsystem.validation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagementsystem.constants.Messages.ErrorMessage;
import com.studentmanagementsystem.exception.ValidationException;
import com.studentmanagementsystem.model.Course;

/**
 * Validation rules for course data. Each method throws ValidationException
 * when the data is invalid.
 */
public final class CourseValidation {

	private static final Logger logger = LogManager.getLogger(CourseValidation.class);

	private CourseValidation() {
	}

	/**
	 * Checks that the course exists and has a code and a name.
	 */
	public static void validateCourse(Course course) {

		if (course == null) {
			logger.warn("Course validation failed: Course is null");
			throw new ValidationException(ErrorMessage.INVALID_INPUT);
		}

		validateCourseCode(course.getCourseCode());

		if (course.getCourseName() == null || course.getCourseName().trim().isEmpty()) {

			logger.warn("Course validation failed: Course name is empty. Code: {}", course.getCourseCode());

			throw new ValidationException(ErrorMessage.COURSE_NAME_REQUIRED);
		}
	}

	/**
	 * Checks that the course code is not empty.
	 */
	public static void validateCourseCode(String courseCode) {

		if (courseCode == null || courseCode.trim().isEmpty()) {
			logger.warn("Course code validation failed: Code is null or empty");
			throw new ValidationException(ErrorMessage.COURSE_CODE_REQUIRED);
		}
	}
}
