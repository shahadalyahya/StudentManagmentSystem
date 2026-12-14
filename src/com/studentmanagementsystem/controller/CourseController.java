package com.studentmanagementsystem.controller;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

import com.studentmanagementsystem.constants.Messages.ErrorMessage;
import com.studentmanagementsystem.exception.DataAccessException;
import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;
import com.studentmanagementsystem.service.CourseService;
import com.studentmanagementsystem.util.CourseInputHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CourseController {
		
	private  CourseService courseService = new CourseService();
	private final Logger logger = LogManager.getLogger(CourseController.class);
	static Scanner scanner = new Scanner(System.in);
	
	public void showCourseInfo(Course course) {
		System.out.println("----------------------------");
		System.out.println("Course Code : " + course.getCourseCode());
		System.out.println("Course Name : " + course.getCourseName());
		System.out.println("----------------------------");
	}
	
	
	private static void showStudentsInfo(Student student) {
		System.out.println("National ID: "+ student.getNationalId());
		System.out.println("Name: "+ student.getName());
		System.out.println("Age: "+ student.getAge());
		System.out.println("Grade: "+ student.getGrade());
		System.out.println("\n\n");
	}
	
	public void addCourse() {
		System.out.println("\n===== Add New Course =====");
		try {
			String courseCode = CourseInputHandler.readCourseCode();
			String courseName = CourseInputHandler.readCourseName();
			Course course = new Course(courseCode, courseName);
			courseService.addCourse(course);
			logger.info("Course added successfully. Course code: {}", courseCode);
			System.out.println("\nCourse added successfully!");
		} catch (DataAccessException e) {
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
	
	
	public void findCourse() {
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
		} catch (DataAccessException e) {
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
	
	
	public void showCourses() {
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
		} catch (DataAccessException e) {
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
	
	
	public void updateCourse() {
		System.out.println("\n===== Update Course =====");
		logger.debug("Entering updateCourse method");
		try {
			String courseCode = CourseInputHandler.readCourseCode();
			String courseName = CourseInputHandler.readCourseName();
			courseService.updateCourse(courseCode, courseName);
			logger.info("Course updated successfully. Course code: {}", courseCode);
			System.out.println("\nCourse updated successfully!");
		} catch (DataAccessException e) {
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
	
	
	
	public void deleteCourse() {
		System.out.println("\n===== Delete Course =====");
		logger.debug("Entering deleteCourse method");
		try {
			String courseCode = CourseInputHandler.readCourseCode();
			courseService.deleteCourse(courseCode);
			logger.info("Course deleted successfully. Course code: {}", courseCode);
			System.out.println("\nCourse deleted successfully!");
		} catch (DataAccessException e) {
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
	
	public void retriveCourseStudents() {
		System.out.println("\n===== retrive Course Students =====");
		logger.debug("Entering retriveCourseStudents method");
		try {
			String courseCode = CourseInputHandler.readCourseCode();
			List<Student> students =courseService.getStudentsByCourse(courseCode);
			if (students.isEmpty()) {
				System.out.println(ErrorMessage.DATA_NOT_FOUND);
				return ; 
			}
			for(Student student : students) {showStudentsInfo(student);};
			logger.info("retrive Course Students done successfully. Course code: {}", courseCode);
			System.out.println("\netrive Course Students done successfully");
		}catch (DataAccessException e) {
			logger.error("Database error while retriving students", e);
			System.out.println(ErrorMessage.DATABASE_ERROR);
		}catch(RuntimeException e) {
			logger.warn("Failed to retrive Students: {}", e.getMessage());
			System.out.println("Error: " + e.getMessage());
		}catch(Exception e) {
			logger.error("Unexpected error while etriving students", e);
			System.out.println("An unexpected error occurred.");
		}
		logger.debug("Exiting retriveCourseStudents method");
	}
	
	
	
	
	public void showCourseMenu() {
		int option;
		logger.info("Course Management menu opened");
		do {
			System.out.println("\n===== Course Management =====");
			System.out.println("1. Add New Course");
			System.out.println("2. View All Courses");
			System.out.println("3. Search for a Course");
			System.out.println("4. Update Course");
			System.out.println("5. Delete Course");
			System.out.println("6. Retrive Course Students");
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
				case 6:
					logger.info("User selected retrive course students");
					retriveCourseStudents();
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
