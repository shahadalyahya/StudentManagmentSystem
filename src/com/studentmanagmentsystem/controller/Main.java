package com.studentmanagmentsystem.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;
import java.sql.SQLException;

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
	private static CourseDAO courseDAO = new CourseDAOImpl();
	private static CourseService courseService = new CourseService(courseDAO);
	private static StudentDAO studentDBDAO = new StudentDBDAOImpl();
	private static StudentService studentService = new StudentService(studentDBDAO, courseDAO);

	public static void main(String[] args) {

		logger.info("Application started");
		showMainMenu();

	}

	private static void addStudent() {

		while (true) {

			try {
				String nationalId = getValidNationalId();
				String name = StudentInputHandler.readName();
				int age = StudentInputHandler.readAge();
				double grade = StudentInputHandler.readGrade();

				Student student = new Student(nationalId, name, age, grade);

				studentService.addStudent(student);
				System.out.println("Student added successfully!");

				break;
			} catch (IOException e) {
				logger.error("File error while adding student", e);
				System.out.println(ErrorMessage.FILE_ERROR);

			} catch (RuntimeException e) {
				logger.warn("Failed to add student: {}", e.getMessage());
				System.out.println("Error: " + e.getMessage());

			} catch (Exception e) {
				logger.error("Unexpected error while adding student", e);
				System.out.println("An unexpected error occurred while adding the student");
				break;
			}
		}

	}

	private static void showStudent() {

		try {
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
		} catch (IOException e) {
			logger.error("File error retrieving students", e);
			System.out.println(ErrorMessage.FILE_ERROR);

		} catch (RuntimeException e) {
			logger.warn("Failed retrieving student: {}", e.getMessage());
			System.out.println("Error: " + e.getMessage());

		} catch (Exception e) {
			logger.error("Unexpected error while retrieving students", e);
			System.out.println("An unexpected error occurred");
		}

	}

	private static void findStudent() {

		try {
			String nationalId = getValidNationalId();
			Student student = studentService.findStudentByNationalId(nationalId);

			if (student != null) {

				System.out.println(showStudentInfo(student));

			} else {
				System.out.println(ErrorMessage.DATA_NOT_FOUND);
			}
		} catch (IOException e) {
			logger.error("File error while finding student", e);
			System.out.println(ErrorMessage.FILE_ERROR);

		} catch (RuntimeException e) {
			logger.warn("Failed to find student: {}", e.getMessage());
			System.out.println("Error: " + e.getMessage());

		} catch (Exception e) {
			logger.error("Unexpected error while finding student", e);
			System.out.println("An unexpected error occurred while finding student");
		}

	}

	private static void updateStudent() {

		try {
			String nationalId = getValidNationalId();
			Student student = studentService.findStudentByNationalId(nationalId);

			if (student == null) {

				System.out.println("Student not found!");

<<<<<<< HEAD
			return;

		}

		while (true) {
			
			String name = StudentInputHandler.readName();
			int age = StudentInputHandler.readAge();
			double grade = StudentInputHandler.readGrade();

		    boolean updated =studentService.updateStudent(nationalId, name, age, grade);			
		    if (updated) {

				System.out.println("Student updated successfully!");
				break;
			} else {
				System.out.println(ErrorMessage.INVALID_INPUT);
			}
=======
				return;

			}

			while (true) {

				String name = StudentInputHandler.readName();
				int age = StudentInputHandler.readAge();
				double grade = StudentInputHandler.readGrade();

				if (studentService.updateStudent(nationalId, name, age, grade)) {

					System.out.println("Student updated successfully!");

					break;

				} else {

					System.out.println(ErrorMessage.INVALID_INPUT);

				}

			}
		} catch (IOException e) {
			logger.error("File error while updating student", e);
			System.out.println(ErrorMessage.FILE_ERROR);

		} catch (RuntimeException e) {
			logger.warn("Failed to update student: {}", e.getMessage());
			System.out.println("Error: " + e.getMessage());

		} catch (Exception e) {
			logger.error("Unexpected error while updating student", e);
			System.out.println("An unexpected error occurred while updating student");
>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)
		}
	}

	private static void deleteStudent() {

		try {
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
		} catch (IOException e) {
			logger.error("File error while 	deleting student", e);
			System.out.println(ErrorMessage.FILE_ERROR);

		} catch (RuntimeException e) {
			logger.warn("Failed to 	delete student: {}", e.getMessage());
			System.out.println("Error: " + e.getMessage());

		} catch (Exception e) {
			logger.error("Unexpected error while deleting student", e);
			System.out.println("An unexpected error occurred while 	deleting student");
		}

	}

	private static String getValidNationalId() {

		String nationalId = StudentInputHandler.readNationalId();

		while (true) {
			try {
				return StudentValidation.getValidNationalId(nationalId);

			} catch (IllegalArgumentException e) {
				System.out.println(ErrorMessage.INVALID_INPUT);

				nationalId = StudentInputHandler.readNationalId();
			}
		}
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
			String courseCode = CourseInputHandler.readCourseCode();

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
			String courseCode = CourseInputHandler.readCourseCode();
			String courseName = CourseInputHandler.readCourseName();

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
			String courseCode = CourseInputHandler.readCourseCode();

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
		try {
			String nationalId = StudentInputHandler.readNationalId();
			String courseCode = CourseInputHandler.readCourseCode();

			boolean added = studentService.addCourseToStudent(nationalId, courseCode);

			if (added) {
				logger.info("Course {} added to student {}", courseCode, nationalId);
				System.out.println("Student registered successfully!");
			} else {

				System.out.println(ErrorMessage.INVALID_INPUT);
			}

		 } catch (IllegalArgumentException e) {
		    logger.warn("Invalid input while adding course to student: {}", e.getMessage());
		    System.out.println("Error: " + e.getMessage());

		} catch (Exception e) {
		    logger.error("Unexpected error while adding course to student", e);
		    System.out.println(ErrorMessage.UNEXPECTED_ERROR);
		}
	}

	private static void removeCourseFromStudent() {
		try {
			String nationalId = StudentInputHandler.readNationalId();
			String courseCode = CourseInputHandler.readCourseCode();

			boolean removed = studentService.removeCourseFromStudent(nationalId, courseCode);

			if (removed) {
				logger.info("Course {} removed from student {}", courseCode, nationalId);
				System.out.println("Course removed successfully!");
			} else {

				System.out.println(ErrorMessage.DATA_NOT_FOUND);
			}

		} catch (IllegalArgumentException e) {
			System.out.println(e.getMessage());
		} catch (Exception e) {
			logger.error("Unexpected error while removing student", e);
			System.out.println(ErrorMessage.UNEXPECTED_ERROR);
		}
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

	private static void showStudentsByCourse() {

		try {
			String courseCode = CourseInputHandler.readCourseCode();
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
		} catch (IllegalArgumentException e) {
			System.out.println(e.getMessage());
		} catch (Exception e) {
			logger.error("Unexpected error while show student by course", e);
			System.out.println(ErrorMessage.UNEXPECTED_ERROR);
		}
	}

<<<<<<< HEAD
	private static void addStudentToDB() throws SQLException{

			
=======
	private static void addStudentToDB() {

		try {
>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)
			String id = StudentInputHandler.readNationalId();
			String name = StudentInputHandler.readName();
			int age = StudentInputHandler.readAge();
			double grade = StudentInputHandler.readGrade();

			Student student = new Student(id, name, age, grade);

			studentDBDAO.addStudent(student);

			logger.info("Student added to database: {}", id);
			System.out.println("Student added successfully!");
<<<<<<< HEAD

		
=======
		} catch (SQLException e) {
			logger.error("Database error while adding student", e);
			System.out.println(ErrorMessage.DATABASE_ERROR);
		} catch (RuntimeException e) {
			logger.warn("Failed to add students: {}", e.getMessage());
		} catch (Exception e) {
			logger.error("Unexpected error while adding students", e);
			System.out.println("An unexpected error occurred while adding students");
		}

>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)
	}

	private static void showStudentsFromDB()throws SQLException {

		try {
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

	private static void findStudentInDB() throws SQLException{

		try {
			String id = StudentInputHandler.readNationalId();

			Student student = studentDBDAO.findStudentByNationalId(id);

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

	private static void updateStudentInDB()throws SQLException {

		try {
			String id = StudentInputHandler.readNationalId();
			String name = StudentInputHandler.readName();
			int age = StudentInputHandler.readAge();
			double grade = StudentInputHandler.readGrade();
			scanner.nextLine();

			Student student = new Student(id, name, age, grade);

<<<<<<< HEAD
		boolean updated = studentDBDAO.updateStudent(id, name, age, grade);
=======
			boolean updated = studentDBDAO.updateStudent(id, student);

			if (updated) {
				logger.info("Student updated in database: {}", id);
				System.out.println("Student updated successfully!");
			} else {
				logger.warn("Student not found for database update: {}", id);
>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)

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

	private static void deleteStudentFromDB() throws SQLException{

		try {
			String id = StudentInputHandler.readNationalId();

			boolean deleted = studentDBDAO.deleteStudent(id);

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

			}catch (InputMismatchException e) {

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

	/**
	 * Displays the database management menu and handles user selections. Repeats
	 * until the user chooses to return to the previous menu.
	 */
	private static void databaseManagement() {

	    int option;

	    logger.info("Database Management started");

<<<<<<< HEAD
	    do {

	        System.out.println("\n===== Database Management =====");
	        System.out.println("1. Add Student");
	        System.out.println("2. View All Students");
	        System.out.println("3. Find Student");
	        System.out.println("4. Update Student");
	        System.out.println("5. Delete Student");
	        System.out.println("0. Back");
	        System.out.print("Enter your choice: ");
	        
	        try {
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

	        }catch (InputMismatchException e) {
=======
		do {
			try {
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
					break;
				}

			} catch (InputMismatchException e) {
				logger.warn("Invalid input in Database Management menu");
				scanner.nextLine();
				option = -1;
				System.out.println(ErrorMessage.INVALID_INPUT);
			}
>>>>>>> 861ddaa (refactor: generalize exception handling across database operations and standardize error handling in Main)

	            logger.warn("Invalid input in Database Management menu");

	            System.out.println(ErrorMessage.INVALID_INPUT);
	            scanner.nextLine();

	            option = -1;

	        } catch (SQLException e) {

	            logger.error("Database operation failed", e);

	            System.out.println(ErrorMessage.DATABASE_ERROR);
	            option = -1;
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