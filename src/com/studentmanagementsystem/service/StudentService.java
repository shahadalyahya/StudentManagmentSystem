package com.studentmanagementsystem.service;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagementsystem.constants.Messages.ErrorMessage;
import com.studentmanagementsystem.constants.ValidationConstants;
import com.studentmanagementsystem.dao.StudentDAO;
import com.studentmanagementsystem.dao.impl.FileStudentDAOImpl;
import com.studentmanagementsystem.dao.impl.StudentDBDAOImpl;
import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;
import com.studentmanagementsystem.validation.StudentValidation;

public class StudentService {

	private StudentDAO studentDAO = new StudentDBDAOImpl();
	private StudentDAO fileStudentDAO = new FileStudentDAOImpl();
	private static final Logger logger = LogManager.getLogger(StudentService.class);

	/**
	 * Validates student information and adds the student if all data is valid and
	 * the national ID is unique
	 *
	 * @param student the student to be added
	 */
	public void addStudent(Student student) throws Exception {

		StudentValidation.getValidNationalId(student.getNationalId());
		StudentValidation.getValidName(student.getName());
		StudentValidation.getValidAge(student.getAge());
		StudentValidation.getValidGrade(student.getGrade());
		try {
			logger.info("Checking student existence in database: {}", student.getNationalId());
			if (studentDAO.findStudentByNationalId(student.getNationalId()) != null) {
				throw new IllegalArgumentException(ErrorMessage.DATA_ALREADY_EXISTS);
			}
			logger.info("Student not found. Attempting to save in database.");
			studentDAO.addStudent(student);
			logger.info("Student saved successfully in database: {}", student.getNationalId());

		} catch (IllegalArgumentException e) {
			throw e;

		} catch (Exception e) {
			logger.warn("Database operation failed for student: {}", student.getNationalId(), e);
			logger.warn("Switching to file storage as fallback");
			fileStudentDAO.addStudent(student);
			logger.info("Student saved successfully in file: {}", student.getNationalId());

		}
	}

	public List<Student> getAllStudents() throws Exception {
		return studentDAO.getAllStudents();
	}

	public Student findStudentByNationalId(String nationalId) throws Exception {
		StudentValidation.getValidNationalId(nationalId);
		return studentDAO.findStudentByNationalId(nationalId);
	}

	public boolean updateStudent(String nationalId, String name, int age, double grade) throws Exception {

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

	public boolean deleteStudent(String nationalId) throws Exception {
		return studentDAO.deleteStudent(nationalId);
	}

	/**
	 * Retrieves all courses registered by a student
	 */
	public List<Course> getStudentCourses(String nationalId) throws Exception {

		StudentValidation.getValidNationalId(nationalId);

		return studentDAO.getCoursesByStudent(nationalId);
	}

	public String studentStatus(double grade) {
		return grade >= ValidationConstants.PASS_GRADE ? "Passed" : "Failed";
	}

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