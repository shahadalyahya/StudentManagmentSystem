package com.studentmanagmentsystem.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.studentmanagmentsystem.constants.ErrorMessage;
import com.studentmanagmentsystem.dao.impl.CourseDAOImpl;
import com.studentmanagmentsystem.dao.impl.CourseDBDAOImpl;
import com.studentmanagmentsystem.dao.impl.FileStudentDAOImpl;
import com.studentmanagmentsystem.dao.impl.StudentDAOImpl;
import com.studentmanagmentsystem.model.Course;
import com.studentmanagmentsystem.model.Student;
import com.studentmanagmentsystem.service.CourseService;
import com.studentmanagmentsystem.service.StudentService;
import com.studentmanagmentsystem.util.CourseInputHandler;
import com.studentmanagmentsystem.util.StudentInputHandler;
import com.studentmanagmentsystem.validation.StudentValidation;
import com.studentmanagmentsystem.dao.StudentDAO;
import com.studentmanagmentsystem.dao.CourseDAO;
import com.studentmanagmentsystem.dao.impl.StudentDBDAOImpl;

/**
 * Provides the main entry point and user interface for the Student Management
 * System
 * 
 * Handles user input and displays student information
 */
public class Main {
	static Scanner scanner = new Scanner(System.in);

	private static final Logger logger = LogManager.getLogger(Main.class);

	private static StudentDAO studentDAO = new StudentDAOImpl();

	private static CourseDAO courseDAO = new CourseDBDAOImpl();

	private static StudentDAO studentDBDAO = new StudentDBDAOImpl();

	private static StudentService studentService = new StudentService(studentDBDAO, courseDAO);

	private static CourseService courseService = new CourseService(courseDAO);

	public static void main(String[] args) {
		logger.info("Application started");
		showMainMenu();
	}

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

	private static void addCourse() {
		System.out.println("\n===== Add New Course =====");
		try {
			String courseCode = CourseInputHandler.readCourseCode();
			String courseName = CourseInputHandler.readCourseName();
			Course course = new Course(courseCode, courseName);
			courseService.addCourse(course);
			logger.info("Course added successfully. Course code: {}", courseCode);
			System.out.println("\nCourse added successfully!");
		} catch (SQLException e) {
			logger.error("Database error while adding course", e);
			System.out.println(ErrorMessage.DATABASE_ERROR);
		} catch (RuntimeException e) {
			logger.warn("Failed to add course: {}", e.getMessage());
			System.out.println("Error: " + e.getMessage());
		} catch (Exception e) {
			logger.error("Unexpected error while adding course", e);
			System.out.println("An unexpected error occurred.");
		}
	}

	private static void findCourse() {
		System.out.println("\n===== Search for a Course =====");
		try {
			String courseCode = CourseInputHandler.readCourseCode();
			Course course = courseService.findCourseByCode(courseCode);
			if (course != null) {
				logger.info("Course found. Course code: {}", courseCode);
				showCourseInfo(course);
			} else {
				logger.warn("Course not found. Course code: {}", courseCode);
				System.out.println(ErrorMessage.DATA_NOT_FOUND);
			}
		} catch (SQLException e) {
			logger.error("Database error while searching for course", e);
			System.out.println(ErrorMessage.DATABASE_ERROR);
		} catch (RuntimeException e) {
			logger.warn("Failed to find course: {}", e.getMessage());
			System.out.println("Error: " + e.getMessage());
		} catch (Exception e) {
			logger.error("Unexpected error while searching for course", e);
			System.out.println("An unexpected error occurred.");
		}
	}

	private static void showCourses() {
		System.out.println("\n===== All Courses =====");
		try {
			List<Course> courses = courseService.getAllCourses();
			if (courses.isEmpty()) {
				logger.info("No courses found.");
				System.out.println(ErrorMessage.DATA_NOT_FOUND);
				return;
			}
			logger.info("Displaying {} courses.", courses.size());
			for (Course course : courses) {
				showCourseInfo(course);
			}
		} catch (SQLException e) {
			logger.error("Database error while retrieving courses", e);
			System.out.println(ErrorMessage.DATABASE_ERROR);
		} catch (RuntimeException e) {
			logger.warn("Failed to retrieve courses: {}", e.getMessage());
			System.out.println("Error: " + e.getMessage());
		} catch (Exception e) {
			logger.error("Unexpected error while retrieving courses", e);
			System.out.println("An unexpected error occurred.");
		}
	}

	public static void updateCourse() {
		System.out.println("\n===== Update Course =====");
		logger.debug("Entering updateCourse method");
		try {
			String courseCode = CourseInputHandler.readCourseCode();
			String courseName = CourseInputHandler.readCourseName();
			courseService.updateCourse(courseCode, courseName);
			logger.info("Course updated successfully. Course code: {}", courseCode);
			System.out.println("\nCourse updated successfully!");
		} catch (SQLException e) {
			logger.error("Database error while updating course", e);
			System.out.println(ErrorMessage.DATABASE_ERROR);
		} catch (RuntimeException e) {
			logger.warn("Failed to update course: {}", e.getMessage());
			System.out.println("Error: " + e.getMessage());
		} catch (Exception e) {
			logger.error("Unexpected error while updating course", e);
			System.out.println("An unexpected error occurred.");
		}
		logger.debug("Exiting updateCourse method");
	}

	public static void deleteCourse() {
		System.out.println("\n===== Delete Course =====");
		logger.debug("Entering deleteCourse method");
		try {
			String courseCode = CourseInputHandler.readCourseCode();
			courseService.deleteCourse(courseCode);
			logger.info("Course deleted successfully. Course code: {}", courseCode);
			System.out.println("\nCourse deleted successfully!");
		} catch (SQLException e) {
			logger.error("Database error while deleting course", e);
			System.out.println(ErrorMessage.DATABASE_ERROR);
		} catch (RuntimeException e) {
			logger.warn("Failed to delete course: {}", e.getMessage());
			System.out.println("Error: " + e.getMessage());
		} catch (Exception e) {
			logger.error("Unexpected error while deleting course", e);
			System.out.println("An unexpected error occurred.");
		}
		logger.debug("Exiting deleteCourse method");
	}

	private static void showCourseInfo(Course course) {
		System.out.println("----------------------------");
		System.out.println("Course Code : " + course.getCourseCode());
		System.out.println("Course Name : " + course.getCourseName());
		System.out.println("----------------------------");
	}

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
				showCourseInfo(course);
			}
		} catch (IllegalArgumentException e) {
			System.out.println(e.getMessage());
		} catch (Exception e) {
			logger.error("Unexpected error while showing student courses", e);
			System.out.println(ErrorMessage.UNEXPECTED_ERROR);
		}
	}

	private static void addStudent() {
		try {
			String id = StudentInputHandler.readNationalId();
			String name = StudentInputHandler.readName();
			int age = StudentInputHandler.readAge();
			double grade = StudentInputHandler.readGrade();
			Student student = new Student(id, name, age, grade);
			studentService.addStudent(student);
			logger.info("Student added to database: {}", id);
			System.out.println("Student added successfully!");
		} catch (SQLException e) {
			logger.error("Database error while adding student", e);
			System.out.println(ErrorMessage.DATABASE_ERROR);
		} catch (RuntimeException e) {
			logger.warn("Failed to add students: {}", e.getMessage());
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

	private static void showMainMenu() {
		boolean running = true;
		while (running) {
			System.out.println("\n===== Main Menu =====");
			System.out.println("1. Student Management");
			System.out.println("2. Course Management");
			System.out.println("0. Exit");
			System.out.print("Enter your choice: ");
			try {
				int option = scanner.nextInt();
				scanner.nextLine();
				logger.debug("Main menu option selected: {}", option);
				switch (option) {
				case 1:
					logger.info("Opening Student Management menu");
					showStudentMenu();
					break;
				case 2:
					logger.info("Opening Course Management menu");
					showCourseMenu();
					break;
				case 0:
					running = false;
					logger.info("Application exited by user");
					System.out.println("Exiting the system...");
					break;
				default:
					logger.warn("Invalid main menu option: {}", option);
					System.out.println(ErrorMessage.INVALID_INPUT);
				}
			} catch (InputMismatchException e) {
				logger.warn("Invalid input in Main Menu. A number was expected");
				System.out.println(ErrorMessage.INVALID_INPUT);
				scanner.nextLine();
			}
		}
	}

	private static void showStudentMenu() {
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

	/**
	 * Displays the database management menu and handles user selections. Repeats
	 * until the user chooses to return to the previous menu.
	 */

	private static void showCourseMenu() {
		int option;
		logger.info("Course Management menu opened");
		do {
			System.out.println("\n===== Course Management =====");
			System.out.println("1. Add New Course");
			System.out.println("2. View All Courses");
			System.out.println("3. Search for a Course");
			System.out.println("4. Update Course");
			System.out.println("5. Delete Course");
			System.out.println("0. Back to Main Menu");
			System.out.print("Enter your choice: ");
			try {
				option = scanner.nextInt();
				scanner.nextLine();
				logger.debug("Course menu option selected: {}", option);
				switch (option) {
				case 1:
					logger.info("User selected Add Course");
					addCourse();
					break;
				case 2:
					logger.info("User selected View All Courses");
					showCourses();
					break;
				case 3:
					logger.info("User selected Search Course");
					findCourse();
					break;
				case 4:
					logger.info("User selected update Course");
					updateCourse();
					break;
				case 5:
					logger.info("User selected delete Course");
					deleteCourse();
					break;
				case 0:
					logger.info("User returned to Main Menu from Course Management");
					System.out.println("\nReturning to Main Menu...");
					break;
				default:
					logger.warn("Invalid Course menu option: {}", option);
					System.out.println(ErrorMessage.INVALID_INPUT);
				}
			} catch (InputMismatchException e) {
				logger.warn("Invalid input in Course Management menu");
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
		System.out.println("9. View Students by Course");
		System.out.println("0. Back to Main Menu");
		System.out.print("\nEnter your choice: ");
	}
}