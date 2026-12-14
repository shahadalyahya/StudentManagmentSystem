package com.studentmanagementsystem.dao.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagementsystem.dao.StudentDAO;
import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;

/**
 * Keeps students in a list in memory. The data is lost when the application
 * stops, and course registrations are not kept here.
 */
public class StudentMemoryDAOImpl implements StudentDAO {

	private static final Logger logger = LogManager.getLogger(StudentMemoryDAOImpl.class);

	private final List<Student> students = new ArrayList<>();

	@Override
	public void addStudent(Student student) {
		students.add(student);
		logger.info("Student added to memory: {}", student.getNationalId());
	}

	@Override
	public boolean deleteStudent(String nationalId) {

		Student student = findStudentByNationalId(nationalId);

		if (student == null) {
			logger.warn("Student not found in memory: {}", nationalId);
			return false;
		}

		students.remove(student);
		logger.info("Student deleted from memory: {}", nationalId);
		return true;
	}

	/**
	 * Returns a copy of the list so the original list cannot be changed from
	 * outside
	 */
	@Override
	public List<Student> getAllStudents() {
		return new ArrayList<>(students);
	}

	@Override
	public Student findStudentByNationalId(String nationalId) {

		for (Student student : students) {
			if (student.getNationalId().equals(nationalId)) {
				return student;
			}
		}
		return null;
	}

	@Override
	public boolean updateStudent(String nationalId, Student updatedStudent) {

		Student student = findStudentByNationalId(nationalId);

		if (student == null) {
			logger.warn("Student not found in memory: {}", nationalId);
			return false;
		}

		student.setName(updatedStudent.getName());
		student.setAge(updatedStudent.getAge());
		student.setGrade(updatedStudent.getGrade());

		logger.info("Student updated in memory: {}", nationalId);
		return true;
	}

	@Override
	public List<Course> getCoursesByStudent(String nationalId) {
		logger.debug("Course registrations are not kept in memory: {}", nationalId);
		return new ArrayList<>();
	}
}
