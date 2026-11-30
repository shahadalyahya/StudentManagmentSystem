package com.studentmanagmentsystem.validation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagmentsystem.model.Course;
import com.studentmanagmentsystem.service.CourseService;

public class courseValidation {
	
	private static final Logger logger = LogManager.getLogger(CourseService.class);

	
	public static void validateCourse(Course course) {

		if (course == null) {

			logger.warn("Course validation failed: Course is null.");

			throw new IllegalArgumentException("Course cannot be null");
		}

		validateCourseCode(course.getCourseCode());

		if (course.getCourseName() == null || course.getCourseName().trim().isEmpty()) {

			logger.warn("Course validation failed: Course name is empty. Code: {}", course.getCourseCode());

			throw new IllegalArgumentException("Course name cannot be empty");
		}
	}
	
	
	public static void validateCourseCode(String courseCode) {

		if (courseCode == null || courseCode.trim().isEmpty()) {

			logger.warn("Course code validation failed: Code is null or empty.");

			throw new IllegalArgumentException("Course code cannot be empty");
		}
	}
}
