package com.studentmanagementsystem;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagementsystem.constants.Messages.ErrorMessage;
import com.studentmanagementsystem.constants.Messages.Prompt;
import com.studentmanagementsystem.controller.CourseController;
import com.studentmanagementsystem.controller.StudentController;
import com.studentmanagementsystem.util.ConsoleInput;

/**
 * Entry point of the Student Management System. Creates the controllers, then
 * shows the main menu.
 */
public class Main {

	private static final Logger logger = LogManager.getLogger(Main.class);

	public static void main(String[] args) {
		logger.info("Application started");

		StudentController studentController = new StudentController();
		CourseController courseController = new CourseController();

		int option;
		do {
			System.out.println("\n===== Main Menu =====");
			System.out.println("1. Student Management");
			System.out.println("2. Course Management");
			System.out.println("0. Exit");
			option = ConsoleInput.readInt(Prompt.MENU_CHOICE);
			logger.debug("Main menu option selected: {}", option);

			switch (option) {
			case 1:
				studentController.showMenu();
				break;
			case 2:
				courseController.showMenu();
				break;
			case 0:
				System.out.println("Exiting the system...");
				break;
			default:
				logger.warn("Invalid main menu option: {}", option);
				System.out.println(ErrorMessage.INVALID_INPUT);
			}
		} while (option != 0);

		logger.info("Application exited by user");
	}
}
