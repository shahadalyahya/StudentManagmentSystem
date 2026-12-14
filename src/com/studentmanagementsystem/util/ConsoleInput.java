package com.studentmanagementsystem.util;

import java.util.Scanner;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagementsystem.constants.Messages.ErrorMessage;

/**
 * Reads user input from the console using one shared Scanner. Number methods
 * keep asking until the user enters a valid number.
 */
public final class ConsoleInput {

	private static final Logger logger = LogManager.getLogger(ConsoleInput.class);

	private static final Scanner scanner = new Scanner(System.in);

	private ConsoleInput() {
	}

	/**
	 * Shows the prompt and returns the entered text without extra spaces.
	 */
	public static String readText(String prompt) {
		System.out.print(prompt);
		return scanner.nextLine().trim();
	}

	/**
	 * Shows the prompt until the user enters a whole number.
	 */
	public static int readInt(String prompt) {
		while (true) {
			String input = readText(prompt);
			try {
				return Integer.parseInt(input);
			} catch (NumberFormatException e) {
				logger.warn("Invalid number entered: {}", input);
				System.out.println(ErrorMessage.INVALID_NUMBER);
			}
		}
	}

	/**
	 * Shows the prompt until the user enters a number.
	 */
	public static double readDouble(String prompt) {
		while (true) {
			String input = readText(prompt);
			try {
				return Double.parseDouble(input);
			} catch (NumberFormatException e) {
				logger.warn("Invalid number entered: {}", input);
				System.out.println(ErrorMessage.INVALID_NUMBER);
			}
		}
	}
}
