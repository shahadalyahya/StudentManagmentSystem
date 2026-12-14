package com.studentmanagementsystem.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Student {

	private String name;
	private int age;
	private double grade;
	private final String nationalId;
	private List<Course> courses = new ArrayList<>();

	public Student(String nationalId, String name, int age, double grade) {
		this.name = name;
		this.age = age;
		this.grade = grade;
		this.nationalId = nationalId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getAge() {
		return age;
	}

	public void setAge(int age) {
		this.age = age;
	}

	public double getGrade() {
		return grade;
	}

	public void setGrade(double grade) {
		this.grade = grade;
	}

	public String getNationalId() {
		return nationalId;
	}

	public List<Course> getCourses() {
		return courses;
	}

	public void setCourses(List<Course> courses) {
		this.courses = courses;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}

		if (obj == null || getClass() != obj.getClass()) {
			return false;
		}

		Student other = (Student) obj;

		return Objects.equals(nationalId, other.nationalId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(nationalId);
	}

}
