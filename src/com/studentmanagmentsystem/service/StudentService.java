package com.studentmanagmentsystem.service;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagmentsystem.constants.ErrorMessage;
import com.studentmanagmentsystem.dao.CourseDAO;
import com.studentmanagmentsystem.dao.StudentDAO;
import com.studentmanagmentsystem.model.Course;
import com.studentmanagmentsystem.model.Student;
import com.studentmanagmentsystem.validation.StudentValidation;

public class StudentService {

	private StudentDAO studentDAO;
	private CourseDAO courseDAO;
	private StudentDAO fileStudentDAO;
	private static final Logger logger = LogManager.getLogger(StudentService.class);

	/**
	 * Creates a StudentService with the specified DAOs
	 */
	public StudentService(StudentDAO studentDAO, StudentDAO fileStudentDAO, CourseDAO courseDAO) {
		this.studentDAO = studentDAO;
		this.courseDAO = courseDAO;
		this.fileStudentDAO = fileStudentDAO;
	}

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

		Student student = studentDAO.findStudentByNationalId(nationalId);

		if (student == null) {
			return false;
		}

		StudentValidation.getValidName(student.getName());
		StudentValidation.getValidAge(student.getAge());
		StudentValidation.getValidGrade(student.getGrade());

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

		return studentDAO.getStudentCourses(nationalId);
	}

	public String studentStatus(double grade) {
		return grade >= 60 ? "Passed" : "Failed";
	}

	public String getGradeLevel(double grade) {

		if (grade >= 90) {
			return "Excellent";
		} else if (grade >= 80) {
			return "Very Good";
		} else if (grade >= 70) {
			return "Good";
		} else if (grade >= 60) {
			return "Pass";
		} else {
			return "Fail";
		}
	}
}