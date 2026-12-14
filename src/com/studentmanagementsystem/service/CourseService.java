
package com.studentmanagementsystem.service;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagementsystem.constants.Messages.ErrorMessage;
import com.studentmanagementsystem.dao.CourseDAO;
import com.studentmanagementsystem.dao.impl.CourseDBDAOImpl;
import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;
import com.studentmanagementsystem.validation.CourseValidation;

public class CourseService {

	private static final Logger logger = LogManager.getLogger(CourseService.class);
	private CourseDAO courseDAO = new CourseDBDAOImpl();


	public void addCourse(Course course) throws Exception{

		logger.debug("Starting course addition");
		CourseValidation.validateCourse(course);

		if (courseDAO.findCourseByCode(course.getCourseCode()) != null) {
			logger.warn("Cannot add course. Course already exists: {}", course.getCourseCode());
			throw new IllegalArgumentException(ErrorMessage.DATA_ALREADY_EXISTS);
		}

		courseDAO.addCourse(course);
		logger.info("Course added successfully: {}", course.getCourseCode());
	}

	public List<Course> getAllCourses() throws Exception{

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
	public Course findCourseByCode(String courseCode) throws Exception{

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

	public void updateCourse(String courseCode, String name) throws Exception{

		logger.info("Entering updateCourse method");
		CourseValidation.validateCourseCode(courseCode);
		logger.debug("Course code validated successfully: {}", courseCode);
		courseDAO.updateCourse(courseCode, name);
		logger.info("Exiting updateCourse method");
	}

	public void deleteCourse(String courseCode) throws Exception{

		logger.info("Entering deleteCourse method");
		CourseValidation.validateCourseCode(courseCode);
		logger.debug("Course code validated successfully: {}", courseCode);
		courseDAO.deleteCourse(courseCode);
		logger.info("Exiting deleteCourse method");
	}
	
	
	public List<Student> retriveCourseStudents(String courseCode)throws Exception{
		logger.info("Entering retriveCourseStudents method");
		CourseValidation.validateCourseCode(courseCode);
		logger.debug("Course code validated successfully: {}", courseCode);
		List<Student> students = courseDAO.retriveCourseStudents(courseCode);
		logger.info("Exiting retriveCourseStudents method");
		return students;
	}
}
