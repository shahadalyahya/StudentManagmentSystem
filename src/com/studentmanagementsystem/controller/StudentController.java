package com.studentmanagementsystem.controller;

import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagementsystem.constants.Messages.ErrorMessage;
import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;
import com.studentmanagementsystem.service.StudentService;
import com.studentmanagementsystem.util.StudentInputHandler;

public class StudentController {

	private static Scanner scanner = new Scanner(System.in);
	private static final StudentService studentService = new StudentService();
	private static final Logger logger = LogManager.getLogger(StudentController.class);

	private static void addStudent() {
		try {
			String id = StudentInputHandler.readNationalId();
			String name = StudentInputHandler.readName();
			int age = StudentInputHandler.readAge();
			double grade = StudentInputHandler.readGrade();
			Student student = new Student(id, name, age, grade);
			studentService.addStudent(student);
			System.out.println("Student added successfully!");
		} catch (SQLException e) {
			logger.error("Database error while adding student", e);
			System.out.println(ErrorMessage.DATABASE_ERROR);
		} catch (RuntimeException e) {
			logger.warn("Failed to add students: {}", e.getMessage());
		    System.out.println("Error: " + e.getMessage());
		} catch (Exception e) {
			logger.error("Unexpected error while adding students", e);
			System.out.println("An unexpected error occurred while adding students");
		}
	}

	private static void showStudent() {
		try {
			List<Student> students = studentService.getAllStudents();
			if (students.isEmpty()) {
				System.out.println(ErrorMessage.DATA_NOT_FOUND);
				return;
			}
			for (Student student : students) {
				System.out.println(showStudentInfo(student));
				System.out.println("-------------------------");
			}
			logger.info("Displayed {} students from database", students.size());
		} catch (SQLException e) {
			logger.error("Database error while retrieving students data", e);
			System.out.println(ErrorMessage.DATABASE_ERROR);
		} catch (RuntimeException e) {
			logger.warn("Failed to retrieve students: {}", e.getMessage());
			System.out.println("Error: " + e.getMessage());
		} catch (Exception e) {
			logger.error("Unexpected error while retrieving students data", e);
			System.out.println("An unexpected error occurred while retrieving students data");
		}
	}

	private static void findStudent() {
		try {
			String id = StudentInputHandler.readNationalId();
			Student student = studentService.findStudentByNationalId(id);
			if (student != null) {
				System.out.println(showStudentInfo(student));
				logger.info("Student found in database: {}", id);
			} else {
				System.out.println(ErrorMessage.DATA_NOT_FOUND);
				logger.warn("Student not found in database: {}", id);
			}
		} catch (SQLException e) {
			logger.error("Database error while finding students", e);
			System.out.println(ErrorMessage.DATABASE_ERROR);
		} catch (RuntimeException e) {
			logger.warn("Failed to finding student: {}", e.getMessage());
			System.out.println("Error: " + e.getMessage());
		} catch (Exception e) {
			logger.error("Unexpected error while finding student", e);
			System.out.println("An unexpected error occurred while finding student");
		}
	}

	private static void updateStudent() {
		try {
			String id = StudentInputHandler.readNationalId();
			String name = StudentInputHandler.readName();
			int age = StudentInputHandler.readAge();
			double grade = StudentInputHandler.readGrade();
			scanner.nextLine();
			boolean updated = studentService.updateStudent(id, name, age, grade);
			if (updated) {
				logger.info("Student updated in database: {}", id);
				System.out.println("Student updated successfully!");
			} else {
				logger.warn("Student not found for database update: {}", id);
				System.out.println(ErrorMessage.DATA_NOT_FOUND);
			}
		} catch (SQLException e) {
			logger.error("Database error while updating student", e);
			System.out.println(ErrorMessage.DATABASE_ERROR);
		} catch (RuntimeException e) {
			logger.warn("Failed to update students: {}", e.getMessage());
			System.out.println(ErrorMessage.DATABASE_ERROR);
		} catch (Exception e) {
			logger.error("Unexpected error while updating students", e);
			System.out.println("An unexpected error occurred while updating students");
		}
	}

	private static void deleteStudent() {
		try {
			String id = StudentInputHandler.readNationalId();
			boolean deleted = studentService.deleteStudent(id);
			if (deleted) {
				logger.info("Student deleted from database: {}", id);
				System.out.println("Student deleted successfully!");
			} else {
				logger.warn("Student not found for database deletion: {}", id);
				System.out.println(ErrorMessage.DATA_NOT_FOUND);
			}
		} catch (SQLException e) {
			logger.error("Database error while deleting students", e);
			System.out.println(ErrorMessage.DATABASE_ERROR);
		} catch (RuntimeException e) {
			logger.warn("Failed to deleting students: {}", e.getMessage());
			System.out.println("Error: " + e.getMessage());
		} catch (Exception e) {
			logger.error("Unexpected error while deleting students", e);
			System.out.println("An unexpected error occurred while deleting students");
		}
	}

	/**
	 * Displays student information including grade level, status, and registered
	 * courses
	 */
	private static String showStudentInfo(Student student) {
		try {
			StringBuilder info = new StringBuilder();
			info.append("Student information: \n").append("National ID: ").append(student.getNationalId())
					.append("\nName: ").append(student.getName()).append("\nAge: ").append(student.getAge())
					.append("\nGrade: ").append(student.getGrade()).append("\nGrade Level: ")
					.append(studentService.getGradeLevel(student.getGrade())).append("\nStatus: ")
					.append(studentService.studentStatus(student.getGrade())).append("\nCourses: ");
			if (student.getCourses().isEmpty()) {
				info.append("No courses registered");
			} else {
				for (Course course : student.getCourses()) {
					info.append("\n- ").append(course.getCourseCode()).append(" : ").append(course.getCourseName());
				}
			}
			return info.toString();
		} catch (Exception e) {
			logger.error("Unexpected error while displaying student information", e);
			return ErrorMessage.UNEXPECTED_ERROR;
		}
	}

	/**
	 * Displays all registered courses for a student
	 */
	private static void showStudentCourses() {
		try {
			String nationalId = StudentInputHandler.readNationalId();
			Student student = studentService.findStudentByNationalId(nationalId);
			if (student == null) {
				System.out.println(ErrorMessage.DATA_NOT_FOUND);
				return;
			}
			List<Course> courses = studentService.getStudentCourses(nationalId);
			System.out.println("\nCourses registered by " + student.getName());
			if (courses.isEmpty()) {
				System.out.println(ErrorMessage.DATA_NOT_FOUND);
				return;
			}
			for (Course course : courses) {
				System.out.println("----------------------------");
				System.out.println("Course Code : " + course.getCourseCode());
				System.out.println("Course Name : " + course.getCourseName());
				System.out.println("----------------------------");
			}
		} catch (IllegalArgumentException e) {
			System.out.println(e.getMessage());
		} catch (Exception e) {
			logger.error("Unexpected error while showing student courses", e);
			System.out.println(ErrorMessage.UNEXPECTED_ERROR);
		}
	}

	public void showStudentMenu() {
		int option = 0;
		logger.info("Student Management menu opened");
		do {
			showMenu();
			try {
				option = scanner.nextInt();
				scanner.nextLine();
				logger.debug("Student menu option selected: {}", option);
				switch (option) {
				case 1:
					logger.info("User selected Add Student");
					addStudent();
					break;
				case 2:
					logger.info("User selected View All Students");
					showStudent();
					break;
				case 3:
					logger.info("User selected Search Student");
					findStudent();
					break;
				case 4:
					logger.info("User selected Update Student");
					updateStudent();
					break;
				case 5:
					logger.info("User selected Delete Student");
					deleteStudent();
					break;
				case 6:
					logger.info("User selected View Student Courses");
					showStudentCourses();
					break;
				case 0:
					logger.info("User returned to Main Menu from Student Management");
					System.out.println("\nReturning to Main Menu...");
					break;
				default:
					logger.warn("Invalid Student menu option: {}", option);
					System.out.println(ErrorMessage.INVALID_INPUT);
				}
			} catch (InputMismatchException e) {
				logger.warn("Invalid input in Student Management menu");
				scanner.nextLine();
				option = -1;
				System.out.println(ErrorMessage.INVALID_INPUT);
			}
		} while (option != 0);
	}

	private static void showMenu() {
		System.out.println("\n======================================");
		System.out.println("       STUDENT MANAGEMENT SYSTEM");
		System.out.println("======================================");
		System.out.println("Welcome! Manage your student records");
		System.out.println("\n1. Add New Student");
		System.out.println("2. View All Students");
		System.out.println("3. Search for a Student");
		System.out.println("4. Update Student");
		System.out.println("5. Delete Student");
		System.out.println("6. View Student Courses");
		System.out.println("0. Back to Main Menu");
		System.out.print("\nEnter your choice: ");
	}

}
