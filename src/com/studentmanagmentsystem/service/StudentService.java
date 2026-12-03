package com.studentmanagmentsystem.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.studentmanagmentsystem.constants.ErrorMessage;
import com.studentmanagmentsystem.dao.CourseDAO;
import com.studentmanagmentsystem.dao.StudentDAO;
import com.studentmanagmentsystem.model.Course;
import com.studentmanagmentsystem.model.Student;
import com.studentmanagmentsystem.validation.StudentValidation;

public class StudentService {

	private StudentDAO studentDAO;
	private CourseDAO courseDAO;

	/**
	 * Creates a StudentService with the specified DAOs
	 */
	public StudentService(StudentDAO studentDAO, CourseDAO courseDAO) {
		this.studentDAO = studentDAO;
		this.courseDAO = courseDAO;
	}

	/**
	 * Validates student information and adds the student if all data is valid and
	 * the national ID is unique
	 *
	 * @param student the student to be added
	 */
<<<<<<< HEAD
	public void addStudent(Student student) throws SQLException{
=======
	public void addStudent(Student student)  throws Exception{
>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)

		StudentValidation.getValidNationalId(student.getNationalId());

		if (studentDAO.findStudentByNationalId(student.getNationalId()) != null) {
			throw new IllegalArgumentException(ErrorMessage.DATA_ALREADY_EXISTS);
		}

		StudentValidation.getValidName(student.getName());
		StudentValidation.getValidAge(student.getAge());
		StudentValidation.getValidGrade(student.getGrade());

		studentDAO.addStudent(student);
	}

<<<<<<< HEAD
	public List<Student> getAllStudents() throws SQLException{
		return studentDAO.getAllStudents();
	}

	public Student findStudentByNationalId(String nationalId) throws SQLException{
=======
	public List<Student> getAllStudents()  throws Exception{
		return studentDAO.getAllStudents();
	}

	public Student findStudentByNationalId(String nationalId) throws Exception {
>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)
		StudentValidation.getValidNationalId(nationalId);
		return studentDAO.findStudentByNationalId(nationalId);
	}

<<<<<<< HEAD
	public boolean updateStudent(String nationalId, String name, int age, double grade) throws SQLException{
=======
	public boolean updateStudent(String nationalId, String name, int age, double grade)  throws Exception{
>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)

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

<<<<<<< HEAD
	public boolean deleteStudent(String nationalId)throws SQLException {
=======
	public boolean deleteStudent(String nationalId) throws Exception {
>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)
		return studentDAO.deleteStudent(nationalId);
	}

	/**
	 * Adds a course to a student
	 */
<<<<<<< HEAD
	public boolean addCourseToStudent(String nationalId, String courseCode) throws SQLException{
=======
	public boolean addCourseToStudent(String nationalId, String courseCode) throws Exception {
>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)

		StudentValidation.getValidNationalId(nationalId);

		Student student = studentDAO.findStudentByNationalId(nationalId);

		if (student == null) {
			return false;
		}

		Course course = courseDAO.findCourseByCode(courseCode);

		if (course == null) {
			return false;
		}

		if (student.getCourses().contains(course)) {
			return false;
		}

		student.getCourses().add(course);
		return true;
	}

	/**
	 * Removes a course from a student.
	 */
<<<<<<< HEAD
	public boolean removeCourseFromStudent(String nationalId, String courseCode) throws SQLException{
=======
	public boolean removeCourseFromStudent(String nationalId, String courseCode) throws Exception {
>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)

		StudentValidation.getValidNationalId(nationalId);

		Student student = studentDAO.findStudentByNationalId(nationalId);

		if (student == null) {
			return false;
		}

		Course course = courseDAO.findCourseByCode(courseCode);

		if (course == null) {
			return false;
		}

		return student.getCourses().remove(course);
	}

	/**
	 * Retrieves all courses registered by a student.
	 */
<<<<<<< HEAD
	public List<Course> getStudentCourses(String nationalId) throws SQLException{
=======
	public List<Course> getStudentCourses(String nationalId)  throws Exception{
>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)

		StudentValidation.getValidNationalId(nationalId);

		Student student = studentDAO.findStudentByNationalId(nationalId);

		if (student == null) {
			return new ArrayList<>();
		}

		return new ArrayList<>(student.getCourses());
	}

	/**
	 * Retrieves all students registered in a specific course.
	 */
<<<<<<< HEAD
	public List<Student> getStudentsByCourse(String courseCode)throws SQLException {
=======
	public List<Student> getStudentsByCourse(String courseCode) throws Exception {
>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)

		List<Student> studentsByCourse = new ArrayList<>();
		Course course = courseDAO.findCourseByCode(courseCode);

		if (course == null) {
			return studentsByCourse;
		}

		for (Student student : studentDAO.getAllStudents()) {
			if (student.getCourses().contains(course)) {
				studentsByCourse.add(student);
			}
		}

		return studentsByCourse;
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
