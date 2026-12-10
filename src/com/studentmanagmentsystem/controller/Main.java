package com.studentmanagmentsystem.controller;

import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagmentsystem.constants.ErrorMessage;
import com.studentmanagmentsystem.dao.CourseDAO;
import com.studentmanagmentsystem.dao.impl.CourseDBDAOImpl;
import com.studentmanagmentsystem.model.Course;
import com.studentmanagmentsystem.service.CourseService;
import com.studentmanagmentsystem.util.CourseInputHandler;

/**
 * Provides the main entry point and user interface for the Student Management
 * System
 * 
 * Handles user input and displays student information
 */
public class Main {
	private static Scanner scanner = new Scanner(System.in);

	private static final Logger logger = LogManager.getLogger(Main.class);

	private static CourseDAO courseDAO = new CourseDBDAOImpl();

	private static CourseService courseService = new CourseService(courseDAO);

	private static final StudentController studentController = new StudentController();
	
	public static void main(String[] args) {
		logger.info("Application started");
		showMainMenu();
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
				    studentController.showStudentMenu();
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

}