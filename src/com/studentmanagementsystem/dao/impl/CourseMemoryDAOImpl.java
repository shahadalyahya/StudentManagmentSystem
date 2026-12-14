package com.studentmanagementsystem.dao.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagementsystem.dao.CourseDAO;
import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;

/**
 * Keeps courses in a list in memory. The data is lost when the application
 * stops, and course registrations are not kept here.
 */
public class CourseMemoryDAOImpl implements CourseDAO {

	private static final Logger logger = LogManager.getLogger(CourseMemoryDAOImpl.class);

	private final List<Course> courses = new ArrayList<>();

	@Override
	public void addCourse(Course course) {
		courses.add(course);
		logger.info("Course added to memory: {}", course.getCourseCode());
	}

	@Override
	public Course findCourseByCode(String courseCode) {

		for (Course course : courses) {
			if (course.getCourseCode().equals(courseCode)) {
				return course;
			}
		}
		return null;
	}

	/**
	 * Returns a copy of the list so the original list cannot be changed from
	 * outside
	 */
	@Override
	public List<Course> getAllCourses() {
		return new ArrayList<>(courses);
	}

	@Override
	public boolean updateCourse(String courseCode, String name) {

		Course course = findCourseByCode(courseCode);

		if (course == null) {
			logger.warn("Course not found in memory: {}", courseCode);
			return false;
		}

		course.setCourseName(name);
		logger.info("Course updated in memory: {}", courseCode);
		return true;
	}

	@Override
	public boolean deleteCourse(String courseCode) {

		Course course = findCourseByCode(courseCode);

		if (course == null) {
			logger.warn("Course not found in memory: {}", courseCode);
			return false;
		}

		courses.remove(course);
		logger.info("Course deleted from memory: {}", courseCode);
		return true;
	}

	@Override
	public List<Student> getStudentsByCourse(String courseCode) {
		logger.debug("Course registrations are not kept in memory: {}", courseCode);
		return new ArrayList<>();
	}
}
