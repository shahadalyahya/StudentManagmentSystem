package com.studentmanagementsystem.dao;

import java.util.List;

import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;

/**
 * Defines the data access operations for managing students.
 *
 * Implementations throw DataAccessException when the storage fails.
 */
public interface StudentDAO {

	/**
	 * Adds a new student to the data storage
	 *
	 * @param student the student to be added
	 */
	void addStudent(Student student);

	/**
	 * Deletes a student and their course registrations
	 *
	 * @param nationalId the national ID of the student
	 * @return true if the student was deleted, false if not found
	 */
	boolean deleteStudent(String nationalId);

	/**
	 * Retrieves all students from the data storage
	 *
	 * @return a list containing all students
	 */
	List<Student> getAllStudents();

	/**
	 * Searches for a student using their national ID
	 *
	 * @param nationalId the national ID to search for
	 * @return the student if found, otherwise null
	 */
	Student findStudentByNationalId(String nationalId);

	/**
	 * Updates an existing student's information using their national ID
	 *
	 * @param nationalId     the national ID of the student to be updated
	 * @param updatedStudent the student object containing the updated information
	 * @return true if the student was updated successfully, false if not found
	 */
	boolean updateStudent(String nationalId, Student updatedStudent);

	/**
	 * Retrieves all courses registered by a student
	 *
	 * @param nationalId the national ID of the student
	 * @return a list of the student's courses, empty if none
	 */
	List<Course> getCoursesByStudent(String nationalId);

	// TODO: add registerCourse(nationalId, courseCode) and
	// unregisterCourse(nationalId, courseCode) when course registration is added
}
