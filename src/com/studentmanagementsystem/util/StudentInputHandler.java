package com.studentmanagementsystem.util;
import java.util.Scanner;

public class StudentInputHandler {
	
	static Scanner scanner = new Scanner(System.in);
	
	public static String readNationalId() {
		System.out.print("Enter National ID: ");
		String nationalId = scanner.nextLine();
		return nationalId ;
	}
	
	public static String readName() {
		System.out.println("Enter student name:");
		String name = scanner.nextLine();
		return name;
	}
	
	
	public static int readAge() {
		System.out.println("Enter student age:");
		int age = scanner.nextInt();
		scanner.nextLine();
		return age ;
	}
	
	public static double readGrade() {
		System.out.println("Enter student grade:");
		double grade = scanner.nextDouble();
		scanner.nextLine();
		return grade;
	}
	
	
	
}
