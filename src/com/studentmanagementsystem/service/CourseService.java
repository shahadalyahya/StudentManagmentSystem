
package com.studentmanagementsystem.service;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagementsystem.constants.Messages.ErrorMessage;
import com.studentmanagementsystem.dao.CourseDAO;
import com.studentmanagementsystem.dao.impl.CourseDBDAOImpl;
import com.studentmanagementsystem.exception.ValidationException;
import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;
import com.studentmanagementsystem.validation.CourseValidation;

/**
 * Business logic for courses: validates the input, then calls the DAO.
 */
public class CourseService {

	private static final Logger logger = LogManager.getLogger(CourseService.class);
	private final CourseDAO courseDAO = new CourseDBDAOImpl();

	public CourseService() {
		logger.info("CourseService initialized successfully");
	}

	/**
	 * Validates the course and adds it if the course code is not used.
	 *
	 * @throws ValidationException if the data is invalid or the code already exists
	 */
	public void addCourse(Course course) {

		logger.debug("Starting course addition");
		CourseValidation.validateCourse(course);

		if (courseDAO.findCourseByCode(course.getCourseCode()) != null) {
			logger.warn("Cannot add course. Course already exists: {}", course.getCourseCode());
			throw new ValidationException(ErrorMessage.DATA_ALREADY_EXISTS);
		}

		courseDAO.addCourse(course);
		logger.info("Course added successfully: {}", course.getCourseCode());
	}

	/**
	 * Retrieves all courses.
	 */
	public List<Course> getAllCourses() {

		logger.debug("Retrieving all courses.");
		List<Course> courses = courseDAO.getAllCourses();
		logger.info("Retrieved {} courses successfully.", courses.size());
		return courses;
	}

	/**
	 * Finds a course by its unique course code.
	 *
	 * @param courseCode the unique code of the course
	 * @return the matching course, or null if not found
	 */
	public Course findCourseByCode(String courseCode) {

		CourseValidation.validateCourseCode(courseCode);
		logger.debug("Searching for course: {}", courseCode);

		Course course = courseDAO.findCourseByCode(courseCode);

		if (course == null) {
			logger.warn("Course not found: {}", courseCode);
		} else {
			logger.info("Course retrieved successfully: {}", courseCode);
		}

		return course;
	}

	/**
	 * Updates the name of a course
	 *
	 * @return true if the course was updated, false if not found
	 */
	public boolean updateCourse(String courseCode, String name) {

		CourseValidation.validateCourse(new Course(courseCode, name));
		return courseDAO.updateCourse(courseCode, name);
	}

	/**
	 * Deletes a course using its code
	 *
	 * @return true if the course was deleted, false if not found
	 */
	public boolean deleteCourse(String courseCode) {

		CourseValidation.validateCourseCode(courseCode);
		return courseDAO.deleteCourse(courseCode);
	}

	/**
	 * Retrieves all students registered in a course
	 */
	public List<Student> getStudentsByCourse(String courseCode) {
		CourseValidation.validateCourseCode(courseCode);
		return courseDAO.getStudentsByCourse(courseCode);
	}
}
