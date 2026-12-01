package com.studentmanagmentsystem.controller;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.studentmanagmentsystem.constants.ErrorMessage;
import com.studentmanagmentsystem.dao.impl.CourseDAOImpl;
import com.studentmanagmentsystem.dao.impl.FileStudentDAOImpl;
import com.studentmanagmentsystem.dao.impl.StudentDAOImpl;
import com.studentmanagmentsystem.model.Course;
import com.studentmanagmentsystem.model.Student;
import com.studentmanagmentsystem.service.CourseService;
import com.studentmanagmentsystem.service.StudentService;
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
	private static CourseDAO courseDAO = new CourseDAOImpl();
	private static StudentService studentService = new StudentService(studentDAO, courseDAO);
	private static CourseService courseService = new CourseService(courseDAO);
	private static StudentDAO studentDBDAO = new StudentDBDAOImpl();

	public static void main(String[] args) {

		showMainMenu();

	}

	private static void addStudent() {

		while (true) {

			String nationalId = getValidNationalId();
			System.out.println("Enter student name:");
			String name = scanner.nextLine();

			System.out.println("Enter student age:");
			int age = scanner.nextInt();
			scanner.nextLine();

			System.out.println("Enter student grade:");
			double grade = scanner.nextDouble();
			scanner.nextLine();

			Student student = new Student(nationalId, name, age, grade);

			try {

				studentService.addStudent(student);
				System.out.println("Student added successfully!");

				break;

			} catch (IllegalArgumentException e) {

				System.out.println(e.getMessage());

			}

		}

	}

	private static void showStudent() {

		List<Student> students = studentService.getAllStudents();
		if (students.isEmpty()) {

			System.out.println(ErrorMessage.DATA_NOT_FOUND);

			return;

		}

		System.out.println("\n--- Student List ---");
		for (Student std : students) {

			System.out.println(showStudentInfo(std));
			System.out.println("-------------------------");

		}

	}

	private static void findStudent() {

		String nationalId = getValidNationalId();
		Student student = studentService.findStudentByNationalId(nationalId);

		if (student != null) {

			System.out.println(showStudentInfo(student));

		} else {

			System.out.println(ErrorMessage.DATA_NOT_FOUND);

		}

	}

	private static void updateStudent() {

		String nationalId = getValidNationalId();
		Student student = studentService.findStudentByNationalId(nationalId);

		if (student == null) {

			System.out.println("Student not found!");

			return;

		}

		while (true) {

			System.out.print("Enter new name: ");
			String name = scanner.nextLine();

			System.out.println("Enter student age:");
			int age = scanner.nextInt();

			scanner.nextLine();

			System.out.println("Enter student grade:");
			double grade = scanner.nextDouble();

			scanner.nextLine();

			if (studentService.updateStudent(nationalId, name, age, grade)) {

				System.out.println("Student updated successfully!");

				break;

			} else {

				System.out.println(ErrorMessage.INVALID_INPUT);

			}

		}

	}

	private static void deleteStudent() {

		String nationalId = getValidNationalId();
		Student student = studentService.findStudentByNationalId(nationalId);

		if (student == null) {

			System.out.println(ErrorMessage.DATA_NOT_FOUND);

			return;

		}

		System.out.println("\nStudent Found!!!");
		System.out.println(showStudentInfo(student));
		System.out.println("\nAre you sure you want to delete this student? (Y/N)");

		String confirmation = scanner.nextLine();

		if (confirmation.equalsIgnoreCase("Y")) {

			if (studentService.deleteStudent(nationalId)) {
				System.out.println("Student deleted successfully!");
			}

		} else if (confirmation.equalsIgnoreCase("N")) {

			System.out.println("Delete operation cancelled");

		} else {

			System.out.println(ErrorMessage.INVALID_INPUT);

		}

	}

	private static String getValidNationalId() {

		System.out.print("Enter National ID: ");
		String nationalId = scanner.nextLine();

		while (true) {
			try {
				return StudentValidation.getValidNationalId(nationalId);

			} catch (IllegalArgumentException e) {

				System.out.println(ErrorMessage.INVALID_INPUT);

				System.out.print("Enter National ID again: ");
				nationalId = scanner.nextLine();
			}
		}
	}

	private static String showStudentInfo(Student student) {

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
	}

	private static void addCourse() {

		System.out.println("\n===== Add New Course =====");

		try {
			System.out.print("Enter Course Code: ");
			String courseCode = scanner.nextLine();

			System.out.print("Enter Course Name: ");
			String courseName = scanner.nextLine();

			Course course = new Course(courseCode, courseName);

			courseService.addCourse(course);

			logger.info("Course added successfully. Course Code: {}", courseCode);

			System.out.println("\nCourse added successfully!");

		} catch (IllegalArgumentException e) {

			logger.warn("Failed to add course: {}", e.getMessage());

			System.out.println("Error: " + e.getMessage());
		}
	}

	private static void findCourse() {

		System.out.println("\n===== Search for a Course =====");

		try {
			System.out.print("Enter Course Code: ");
			String courseCode = scanner.nextLine();

			Course course = courseService.findCourseByCode(courseCode);

			if (course != null) {

				logger.info("Course found. Course Code: {}", courseCode);

				showCourseInfo(course);

			} else {

				logger.warn("Course not found. Course Code: {}", courseCode);

				System.out.println(ErrorMessage.DATA_NOT_FOUND);
			}

		} catch (IllegalArgumentException e) {

			logger.warn("Invalid course search input: {}", e.getMessage());

			System.out.println("Error: " + e.getMessage());
		}
	}

	private static void showCourses() {

		System.out.println("\n===== All Courses =====");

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
	}

	public static void updateCourse() {

		System.out.println("\n===== Update Course =====");

		logger.info("Entering updateCourse method");

		try {
			System.out.println("Enter course code: ");
			String courseCode = scanner.nextLine();

			System.out.println("Enter the new name of course: ");
			String courseName = scanner.nextLine();

			courseService.updateCourse(courseCode, courseName);

			logger.info("Course updated successfully. Course code: {}", courseCode);

			System.out.println("\nCourse updated successfully!");

		} catch (IllegalArgumentException e) {

			logger.warn("Failed to update course: {}", e.getMessage());

			System.out.println("Error: " + e.getMessage());
		}

		logger.info("Exiting updateCourse method");
	}

	public static void deleteCourse() {

		System.out.println("\n===== Delete Course =====");

		logger.info("Entering deleteCourse method");

		try {
			System.out.println("Enter course code: ");
			String courseCode = scanner.nextLine();

			courseService.deleteCourse(courseCode);

			logger.info("Course deleted successfully. Course code: {}", courseCode);

			System.out.println("\nCourse deleted successfully!");

		} catch (IllegalArgumentException e) {

			logger.warn("Failed to delete course: {}", e.getMessage());

			System.out.println("Error: " + e.getMessage());
		}

		logger.info("Exiting deleteCourse method");
	}

	private static void showCourseInfo(Course course) {

		System.out.println("----------------------------");
		System.out.println("Course Code : " + course.getCourseCode());
		System.out.println("Course Name : " + course.getCourseName());
		System.out.println("----------------------------");
	}

	private static void addCourseToStudent() {

		System.out.print("Enter Student National ID: ");
		String nationalId = scanner.nextLine();

		System.out.print("Enter Course Code: ");
		String courseCode = scanner.nextLine();

		try {
			boolean added = studentService.addCourseToStudent(nationalId, courseCode);

			if (added) {
				logger.info("Course {} added to student {}", courseCode, nationalId);
				System.out.println("Student registered successfully!");
			} else {
				System.out.println(ErrorMessage.INVALID_INPUT);
			}

		} catch (IllegalArgumentException e) {
			System.out.println(e.getMessage());
		}
	}

	private static void removeCourseFromStudent() {

		System.out.print("Enter Student National ID: ");
		String nationalId = scanner.nextLine();

		System.out.print("Enter Course Code: ");
		String courseCode = scanner.nextLine();

		try {
			boolean removed = studentService.removeCourseFromStudent(nationalId, courseCode);

			if (removed) {
				logger.info("Course {} removed from student {}", courseCode, nationalId);
				System.out.println("Course removed successfully!");
			} else {
				System.out.println(ErrorMessage.DATA_NOT_FOUND);
			}

		} catch (IllegalArgumentException e) {
			System.out.println(e.getMessage());
		}
	}

	private static void showStudentCourses() {

		System.out.print("Enter Student National ID: ");
		String nationalId = scanner.nextLine();

		try {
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
		}
	}

	private static void showStudentsByCourse() {

		System.out.print("Enter Course Code: ");
		String courseCode = scanner.nextLine();

		List<Student> students = studentService.getStudentsByCourse(courseCode);

		if (students.isEmpty()) {
			System.out.println(ErrorMessage.DATA_NOT_FOUND);
			return;
		}

		System.out.println("\nStudents registered in " + courseCode);

		for (Student student : students) {
			System.out.println(showStudentInfo(student));
			System.out.println("-------------------------");
		}
	}

	private static void addStudentToDB() {

		try {
			System.out.print("Enter National ID: ");
			String id = scanner.nextLine();

			System.out.print("Enter Name: ");
			String name = scanner.nextLine();

			System.out.print("Enter Age: ");
			int age = scanner.nextInt();

			System.out.print("Enter Grade: ");
			double grade = scanner.nextDouble();
			scanner.nextLine();

			Student student = new Student(id, name, age, grade);

			studentDBDAO.addStudent(student);

			logger.info("Student added to database: {}", id);
			System.out.println("Student added successfully!");

		} catch (Exception e) {
			logger.error("Failed to add student to database", e);
			System.out.println(ErrorMessage.DATABASE_ERROR);
		}
	}

	private static void showStudentsFromDB() {

		List<Student> students = studentDBDAO.getAllStudents();

		if (students.isEmpty()) {
			System.out.println(ErrorMessage.DATA_NOT_FOUND);
			return;
		}

		for (Student student : students) {
			System.out.println(showStudentInfo(student));
			System.out.println("-------------------------");
		}

		logger.info("Displayed {} students from database", students.size());
	}

	private static void findStudentInDB() {

		System.out.print("Enter National ID: ");
		String id = scanner.nextLine();

		Student student = studentDBDAO.findStudentByNationalId(id);

		if (student != null) {
			System.out.println(showStudentInfo(student));
			logger.info("Student found in database: {}", id);
		} else {
			System.out.println(ErrorMessage.DATA_NOT_FOUND);
			logger.warn("Student not found in database: {}", id);
		}
	}

	private static void updateStudentInDB() {

		System.out.print("Enter National ID: ");
		String id = scanner.nextLine();

		System.out.print("Enter new name: ");
		String name = scanner.nextLine();

		System.out.print("Enter new age: ");
		int age = scanner.nextInt();

		System.out.print("Enter new grade: ");
		double grade = scanner.nextDouble();
		scanner.nextLine();

		Student student = new Student(id, name, age, grade);

		boolean updated = studentDBDAO.updateStudent(id, student);

		if (updated) {
			logger.info("Student updated in database: {}", id);
			System.out.println("Student updated successfully!");
		} else {
			logger.warn("Student not found for database update: {}", id);
			System.out.println(ErrorMessage.DATA_NOT_FOUND);
		}
	}

	private static void deleteStudentFromDB() {

		System.out.print("Enter National ID: ");
		String id = scanner.nextLine();

		boolean deleted = studentDBDAO.deleteStudent(id);

		if (deleted) {
			logger.info("Student deleted from database: {}", id);
			System.out.println("Student deleted successfully!");
		} else {
			logger.warn("Student not found for database deletion: {}", id);
			System.out.println(ErrorMessage.DATA_NOT_FOUND);
		}
	}

	private static void showMainMenu() {

		boolean running = true;

		logger.info("Application started");

		while (running) {

			System.out.println("\n===== Main Menu =====");
			System.out.println("1. Student Management");
			System.out.println("2. Course Management");
			System.out.println("3. Database Management");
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

				case 3:
					logger.info("Opening Database Management");
					databaseManagement();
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

		int option;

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
					logger.info("User selected Register Student in Course");
					addCourseToStudent();
					break;

				case 7:
					logger.info("User selected Remove Student from Course");
					removeCourseFromStudent();
					break;

				case 8:
					logger.info("User selected View Student Courses");
					showStudentCourses();
					break;

				case 9:
					logger.info("User selected View Students by Course");
					showStudentsByCourse();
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

	private static void databaseManagement() {

		int option;

		logger.info("Database Management started");

		do {
			System.out.println("\n===== Database Management =====");
			System.out.println("1. Add Student");
			System.out.println("2. View All Students");
			System.out.println("3. Find Student");
			System.out.println("4. Update Student");
			System.out.println("5. Delete Student");
			System.out.println("0. Back");
			System.out.print("Enter your choice: ");

			option = scanner.nextInt();
			scanner.nextLine();

			switch (option) {

			case 1:
				logger.info("Database: Add Student");
				addStudentToDB();
				break;

			case 2:
				logger.info("Database: View All Students");
				showStudentsFromDB();
				break;

			case 3:
				logger.info("Database: Find Student");
				findStudentInDB();
				break;

			case 4:
				logger.info("Database: Update Student");
				updateStudentInDB();
				break;

			case 5:
				logger.info("Database: Delete Student");
				deleteStudentFromDB();
				break;

			case 0:
				logger.info("Exiting Database Management");
				break;

			default:
				logger.warn("Invalid Database Management option: {}", option);
				System.out.println(ErrorMessage.INVALID_INPUT);
			}

		} while (option != 0);
	}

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
		System.out.println("6. Register Student in Course");
		System.out.println("7. Remove Student from Course");
		System.out.println("8. View Student Courses");
		System.out.println("9. View Students by Course");
		System.out.println("0. Back to Main Menu");
		System.out.print("\nEnter your choice: ");

	}

}