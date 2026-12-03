package com.studentmanagmentsystem.dao;

import java.sql.SQLException;
import java.util.List;

import com.studentmanagmentsystem.model.Student;

/**
 * Defines the data access operations for managing students.
 */
public interface StudentDAO {

	/**
	 * Adds a new student to the data storage
	 *
	 * @param student the student to be added
	 * @throws Exception 
	 */
<<<<<<< HEAD
	public void addStudent(Student student)throws SQLException;
=======
	public void addStudent(Student student) throws Exception;
>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)

	/**
	 * Deletes a student using their national ID
	 *
	 * @param national ID of the student
	 * @return true if the student was deleted, false if not found
	 */
<<<<<<< HEAD
	public boolean deleteStudent(String nationalId)throws SQLException;
=======
	public boolean deleteStudent(String nationalId) throws Exception;
>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)

	/**
	 * Retrieves all students from the data storage
	 *
	 * @return a list containing all students
	 */
<<<<<<< HEAD
	public List<Student> getAllStudents()throws SQLException;
=======
	public List<Student> getAllStudents() throws Exception;
>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)

	/**
	 * Searches for a student using their national ID
	 *
	 * @param nationalId the national ID to search for
	 * @return the student if found, otherwise null
	 */
<<<<<<< HEAD
	public Student findStudentByNationalId(String nationalId)throws SQLException;
=======
	public Student findStudentByNationalId(String nationalId) throws Exception;
>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)

	/**
	 * Updates an existing student's information using their national ID
	 *
	 * @param nationalId the national ID of the student to be updated
	 * @param updatedStudent the student object containing the updated information
	 * @return true if the student was updated successfully, false if not found
	 */
<<<<<<< HEAD
	public boolean updateStudent(String nationalId, Student updatedStudent)throws SQLException;
=======
	public boolean updateStudent(String nationalId, Student updatedStudent) throws Exception;
>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)

}
