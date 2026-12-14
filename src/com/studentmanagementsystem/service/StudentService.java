package com.studentmanagementsystem.service;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagementsystem.constants.Messages.ErrorMessage;
import com.studentmanagementsystem.constants.ValidationConstants;
import com.studentmanagementsystem.dao.StudentDAO;
import com.studentmanagementsystem.dao.impl.FileStudentDAOImpl;
import com.studentmanagementsystem.dao.impl.StudentDBDAOImpl;
import com.studentmanagementsystem.exception.DataAccessException;
import com.studentmanagementsystem.exception.ValidationException;
import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;
import com.studentmanagementsystem.validation.StudentValidation;

/**
 * Business logic for students: validates the input, then calls the DAO.
 * If the database fails while adding a student, the student is saved in the
 * backup file.
 */
public class StudentService {

	private static final Logger logger = LogManager.getLogger(StudentService.class);

	private final StudentDAO studentDAO = new StudentDBDAOImpl();
	// Backup storage used when the database is not available (students only)
	private final StudentDAO fileStudentDAO = new FileStudentDAOImpl();

	/**
	 * Validates student information and adds the student if all data is valid and
	 * the national ID is unique. If the database fails, the student is saved in
	 * the backup file instead.
	 *
	 * @param student the student to be added
	 * @return true if saved in the database, false if saved in the backup file
	 */
	public boolean addStudent(Student student) {

		StudentValidation.getValidNationalId(student.getNationalId());
		StudentValidation.getValidName(student.getName());
		StudentValidation.getValidAge(student.getAge());
		StudentValidation.getValidGrade(student.getGrade());

		try {
			addIfNotExists(studentDAO, student);
			return true;
		} catch (DataAccessException e) {
			// The DAO already logged the database error
			logger.warn("Database is not available. Saving student {} to the backup file", student.getNationalId());
			// TODO: move the students in the backup file to the database when it works again
			addIfNotExists(fileStudentDAO, student);
			return false;
		}
	}

	/**
	 * Adds the student to the given storage, or throws ValidationException if the
	 * national ID already exists there.
	 */
	private void addIfNotExists(StudentDAO dao, Student student) {

		if (dao.findStudentByNationalId(student.getNationalId()) != null) {
			throw new ValidationException(ErrorMessage.DATA_ALREADY_EXISTS);
		}

		dao.addStudent(student);
	}

	/**
	 * Retrieves all students.
	 */
	public List<Student> getAllStudents() {
		return studentDAO.getAllStudents();
	}

	/**
	 * Finds a student using their national ID.
	 *
	 * @return the student, or null if not found
	 */
	public Student findStudentByNationalId(String nationalId) {
		StudentValidation.getValidNationalId(nationalId);
		return studentDAO.findStudentByNationalId(nationalId);
	}

	/**
	 * Validates the new data and updates the student's name, age and grade.
	 *
	 * @return true if updated, false if the student is not found
	 */
	public boolean updateStudent(String nationalId, String name, int age, double grade) {

		StudentValidation.getValidNationalId(nationalId);
		StudentValidation.getValidName(name);
		StudentValidation.getValidAge(age);
		StudentValidation.getValidGrade(grade);

		Student student = studentDAO.findStudentByNationalId(nationalId);

		if (student == null) {
			return false;
		}

		student.setName(name);
		student.setAge(age);
		student.setGrade(grade);

		return studentDAO.updateStudent(nationalId, student);
	}

	/**
	 * Deletes a student using their national ID.
	 *
	 * @return true if deleted, false if not found
	 */
	public boolean deleteStudent(String nationalId) {
		StudentValidation.getValidNationalId(nationalId);
		return studentDAO.deleteStudent(nationalId);
	}

	// TODO: add registerCourse and unregisterCourse after adding them to StudentDAO

	/**
	 * Retrieves all courses registered by a student
	 */
	public List<Course> getStudentCourses(String nationalId) {
		StudentValidation.getValidNationalId(nationalId);
		return studentDAO.getCoursesByStudent(nationalId);
	}

	/**
	 * Returns "Passed" if the grade reaches the pass grade, otherwise "Failed".
	 */
	public String studentStatus(double grade) {
		return grade >= ValidationConstants.PASS_GRADE ? "Passed" : "Failed";
	}

	/**
	 * Returns the grade level (Excellent, Very Good, Good, Pass or Fail).
	 */
	public String getGradeLevel(double grade) {

		if (grade >= ValidationConstants.EXCELLENT_GRADE) {
			return "Excellent";
		} else if (grade >= ValidationConstants.VERY_GOOD_GRADE) {
			return "Very Good";
		} else if (grade >= ValidationConstants.GOOD_GRADE) {
			return "Good";
		} else if (grade >= ValidationConstants.PASS_GRADE) {
			return "Pass";
		} else {
			return "Fail";
		}
	}
}