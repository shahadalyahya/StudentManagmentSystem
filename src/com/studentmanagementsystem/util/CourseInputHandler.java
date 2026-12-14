package com.studentmanagementsystem.util;

import java.util.Scanner ;

public class CourseInputHandler {
	
	static Scanner scanner = new Scanner(System.in);
	
	public static String readCourseCode() {
		System.out.print("Enter Course Code: ");
		String courseCode = scanner.nextLine();
		return courseCode;
	}
	
	public static String readCourseName() {
		System.out.print("Enter Course Name: ");
		String courseName = scanner.nextLine();
		return courseName;
	}
}
