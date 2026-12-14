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
import com.studentmanagementsystem.service.StudentService;
import com.studentmanagementsystem.util.ConsoleInput;
import com.studentmanagementsystem.validation.StudentValidation;

/**
 * Handles the student menu: reads the user choices, calls the service and shows
 * the results.
 */
public class StudentController {

	private static final Logger logger = LogManager.getLogger(StudentController.class);

	private final StudentService studentService = new StudentService();

	/**
	 * Shows the student menu until the user chooses to go back. Errors of each
	 * operation are handled here, so the menu keeps running.
	 */
	public void showMenu() {
		int option;
		logger.info("Student Management menu opened");
		do {
			printMenu();
			option = ConsoleInput.readInt(Prompt.MENU_CHOICE);
			logger.debug("Student menu option selected: {}", option);
			try {
				handleOption(option);
			} catch (ValidationException e) {
				logger.warn("Student operation rejected: {}", e.getMessage());
				System.out.println(e.getMessage());
			} catch (DataAccessException e) {
				// Already logged in the DAO layer
				System.out.println(e.getMessage());
			} catch (RuntimeException e) {
				logger.error("Unexpected error in student menu", e);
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
			addStudent();
			break;
		case 2:
			showAllStudents();
			break;
		case 3:
			findStudent();
			break;
		case 4:
			updateStudent();
			break;
		case 5:
			deleteStudent();
			break;
		case 6:
			showStudentCourses();
			break;
		case 0:
			System.out.println("\nReturning to Main Menu...");
			break;
		default:
			logger.warn("Invalid Student menu option: {}", option);
			System.out.println(ErrorMessage.INVALID_INPUT);
		}
	}

	private void addStudent() {
		String nationalId = readValidNationalId();
		String name = ConsoleInput.readText(Prompt.STUDENT_NAME);
		int age = ConsoleInput.readInt(Prompt.STUDENT_AGE);
		double grade = ConsoleInput.readDouble(Prompt.STUDENT_GRADE);

		if (studentService.addStudent(new Student(nationalId, name, age, grade))) {
			System.out.println(SuccessMessage.STUDENT_ADDED);
		} else {
			System.out.println(SuccessMessage.STUDENT_SAVED_TO_FILE);
		}
	}

	private void showAllStudents() {
		List<Student> students = studentService.getAllStudents();

		if (students.isEmpty()) {
			System.out.println(ErrorMessage.DATA_NOT_FOUND);
			return;
		}

		System.out.println("\n--- Student List ---");
		printStudents(students);
	}

	private void findStudent() {
		Student student = studentService.findStudentByNationalId(readValidNationalId());

		if (student == null) {
			System.out.println(ErrorMessage.DATA_NOT_FOUND);
			return;
		}

		System.out.println(formatStudent(student));
	}

	private void updateStudent() {
		String nationalId = readValidNationalId();

		if (studentService.findStudentByNationalId(nationalId) == null) {
			System.out.println(ErrorMessage.DATA_NOT_FOUND);
			return;
		}

		String name = ConsoleInput.readText(Prompt.STUDENT_NAME);
		int age = ConsoleInput.readInt(Prompt.STUDENT_AGE);
		double grade = ConsoleInput.readDouble(Prompt.STUDENT_GRADE);

		if (studentService.updateStudent(nationalId, name, age, grade)) {
			System.out.println(SuccessMessage.STUDENT_UPDATED);
		} else {
			System.out.println(ErrorMessage.DATA_NOT_FOUND);
		}
	}

	private void deleteStudent() {
		String nationalId = readValidNationalId();
		Student student = studentService.findStudentByNationalId(nationalId);

		if (student == null) {
			System.out.println(ErrorMessage.DATA_NOT_FOUND);
			return;
		}

		System.out.println(formatStudent(student));
		String confirmation = ConsoleInput.readText(Prompt.DELETE_CONFIRMATION);

		if (confirmation.equalsIgnoreCase("Y")) {
			if (studentService.deleteStudent(nationalId)) {
				System.out.println(SuccessMessage.STUDENT_DELETED);
			} else {
				System.out.println(ErrorMessage.DATA_NOT_FOUND);
			}
		} else if (confirmation.equalsIgnoreCase("N")) {
			System.out.println(SuccessMessage.DELETE_CANCELLED);
		} else {
			System.out.println(ErrorMessage.INVALID_INPUT);
		}
	}

	private void showStudentCourses() {
		String nationalId = readValidNationalId();
		Student student = studentService.findStudentByNationalId(nationalId);

		if (student == null) {
			System.out.println(ErrorMessage.DATA_NOT_FOUND);
			return;
		}

		List<Course> courses = studentService.getStudentCourses(nationalId);

		if (courses.isEmpty()) {
			System.out.println(ErrorMessage.DATA_NOT_FOUND);
			return;
		}

		System.out.println("\nCourses registered by " + student.getName());
		for (Course course : courses) {
			System.out.println("- " + course.getCourseCode() + " : " + course.getCourseName());
		}
	}

	/**
	 * Keeps asking for the national ID until a valid one is entered
	 */
	private String readValidNationalId() {
		while (true) {
			try {
				return StudentValidation.getValidNationalId(ConsoleInput.readText(Prompt.NATIONAL_ID));
			} catch (ValidationException e) {
				System.out.println(e.getMessage());
			}
		}
	}

	private void printStudents(List<Student> students) {
		for (Student student : students) {
			System.out.println(formatStudent(student));
			System.out.println("-------------------------");
		}
	}

	/**
	 * Builds the student details with the grade level and status.
	 */
	private String formatStudent(Student student) {
		StringBuilder info = new StringBuilder();
		info.append("Student information: \n").append("National ID: ").append(student.getNationalId())
				.append("\nName: ").append(student.getName()).append("\nAge: ").append(student.getAge())
				.append("\nGrade: ").append(student.getGrade()).append("\nGrade Level: ")
				.append(studentService.getGradeLevel(student.getGrade())).append("\nStatus: ")
				.append(studentService.studentStatus(student.getGrade()));
		return info.toString();
	}

	private void printMenu() {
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
	}
}
