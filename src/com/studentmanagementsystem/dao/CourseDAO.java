package com.studentmanagementsystem.dao;

import java.util.List;

import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;

/**
 * Defines the data access operations for managing courses.
 *
 * Implementations throw DataAccessException when the storage fails.
 */
public interface CourseDAO {

	/**
	 * Adds a new course
	 *
	 * @param course the course to be added
	 */
	void addCourse(Course course);

	/**
	 * Finds a course using its unique course code
	 *
	 * @param courseCode the unique code of the course
	 * @return the matching course, or null if not found
	 */
	Course findCourseByCode(String courseCode);

	/**
	 * Retrieves all available courses
	 *
	 * @return a list containing all courses
	 */
	List<Course> getAllCourses();

	/**
	 * Updates the name of a course
	 *
	 * @param courseCode the code of the course to be updated
	 * @param name       the new course name
	 * @return true if the course was updated, false if not found
	 */
	boolean updateCourse(String courseCode, String name);

	/**
	 * Deletes a course and its student registrations
	 *
	 * @param courseCode the code of the course to be deleted
	 * @return true if the course was deleted, false if not found
	 */
	boolean deleteCourse(String courseCode);

	/**
	 * Retrieves all students registered in a course
	 *
	 * @param courseCode the code of the course
	 * @return a list of the registered students, empty if none
	 */
	List<Student> getStudentsByCourse(String courseCode);
}
