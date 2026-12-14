package com.studentmanagementsystem.controller;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagementsystem.constants.Messages.ErrorMessage;
import com.studentmanagementsystem.constants.Messages.Prompt;
import com.studentmanagementsystem.constants.Messages.SuccessMessage;
import com.studentmanagementsystem.exception.DataAccessException;
import com.studentmanagementsystem.exception.ValidationException;
import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;
import com.studentmanagementsystem.service.CourseService;
import com.studentmanagementsystem.util.ConsoleInput;

/**
 * Handles the course menu: reads the user choices, calls the service and shows
 * the results.
 */
public class CourseController {

	private static final Logger logger = LogManager.getLogger(CourseController.class);

	private final CourseService courseService = new CourseService();

	/**
	 * Shows the course menu until the user chooses to go back. Errors of each
	 * operation are handled here, so the menu keeps running.
	 */
	public void showMenu() {
		int option;
		logger.info("Course Management menu opened");
		do {
			printMenu();
			option = ConsoleInput.readInt(Prompt.MENU_CHOICE);
			logger.debug("Course menu option selected: {}", option);
			try {
				handleOption(option);
			} catch (ValidationException e) {
				logger.warn("Course operation rejected: {}", e.getMessage());
				System.out.println(e.getMessage());
			} catch (DataAccessException e) {
				// Already logged in the DAO layer
				System.out.println(e.getMessage());
			} catch (RuntimeException e) {
				logger.error("Unexpected error in course menu", e);
				System.out.println(ErrorMessage.UNEXPECTED_ERROR);
			}
		} while (option != 0);
	}

	/**
	 * Runs the operation of the selected menu option.
	 */
	private void handleOption(int option) {
		switch (option) {
		case 1:
			addCourse();
			break;
		case 2:
			showAllCourses();
			break;
		case 3:
			findCourse();
			break;
		case 4:
			updateCourse();
			break;
		case 5:
			deleteCourse();
			break;
		case 6:
			showCourseStudents();
			break;
		case 0:
			System.out.println("\nReturning to Main Menu...");
			break;
		default:
			logger.warn("Invalid Course menu option: {}", option);
			System.out.println(ErrorMessage.INVALID_INPUT);
		}
	}

	private void addCourse() {
		System.out.println("\n===== Add New Course =====");
		String courseCode = ConsoleInput.readText(Prompt.COURSE_CODE);
		String courseName = ConsoleInput.readText(Prompt.COURSE_NAME);

		courseService.addCourse(new Course(courseCode, courseName));
		System.out.println(SuccessMessage.COURSE_ADDED);
	}

	private void showAllCourses() {
		System.out.println("\n===== All Courses =====");
		List<Course> courses = courseService.getAllCourses();

		if (courses.isEmpty()) {
			System.out.println(ErrorMessage.DATA_NOT_FOUND);
			return;
		}

		for (Course course : courses) {
			printCourse(course);
		}
	}

	private void findCourse() {
		System.out.println("\n===== Search for a Course =====");
		Course course = courseService.findCourseByCode(ConsoleInput.readText(Prompt.COURSE_CODE));

		if (course == null) {
			System.out.println(ErrorMessage.DATA_NOT_FOUND);
			return;
		}

		printCourse(course);
	}

	private void updateCourse() {
		System.out.println("\n===== Update Course =====");
		String courseCode = ConsoleInput.readText(Prompt.COURSE_CODE);
		String courseName = ConsoleInput.readText(Prompt.COURSE_NAME);

		if (courseService.updateCourse(courseCode, courseName)) {
			System.out.println(SuccessMessage.COURSE_UPDATED);
		} else {
			System.out.println(ErrorMessage.DATA_NOT_FOUND);
		}
	}

	private void deleteCourse() {
		System.out.println("\n===== Delete Course =====");

		if (courseService.deleteCourse(ConsoleInput.readText(Prompt.COURSE_CODE))) {
			System.out.println(SuccessMessage.COURSE_DELETED);
		} else {
			System.out.println(ErrorMessage.DATA_NOT_FOUND);
		}
	}

	private void showCourseStudents() {
		System.out.println("\n===== Students in Course =====");
		String courseCode = ConsoleInput.readText(Prompt.COURSE_CODE);
		List<Student> students = courseService.getStudentsByCourse(courseCode);

		if (students.isEmpty()) {
			System.out.println(ErrorMessage.DATA_NOT_FOUND);
			return;
		}

		System.out.println("\nStudents registered in " + courseCode);
		for (Student student : students) {
			System.out.println("- " + student.getNationalId() + " : " + student.getName());
		}
	}

	private void printCourse(Course course) {
		System.out.println("----------------------------");
		System.out.println("Course Code : " + course.getCourseCode());
		System.out.println("Course Name : " + course.getCourseName());
		System.out.println("----------------------------");
	}

	private void printMenu() {
		System.out.println("\n===== Course Management =====");
		System.out.println("1. Add New Course");
		System.out.println("2. View All Courses");
		System.out.println("3. Search for a Course");
		System.out.println("4. Update Course");
		System.out.println("5. Delete Course");
		System.out.println("6. View Students in Course");
		System.out.println("0. Back to Main Menu");
	}
}
