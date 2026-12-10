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

	private static CourseController courseController = new CourseController();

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
					courseController.showCourseMenu();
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
}