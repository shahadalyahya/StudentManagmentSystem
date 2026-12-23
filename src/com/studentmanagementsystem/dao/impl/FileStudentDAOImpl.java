package com.studentmanagementsystem.dao.impl;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagementsystem.config.ConfigLoader;
import com.studentmanagementsystem.constants.ConfigKeys;
import com.studentmanagementsystem.constants.Messages.ErrorMessage;
import com.studentmanagementsystem.dao.StudentDAO;
import com.studentmanagementsystem.exception.DataAccessException;
import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;

/**
 * Saves students in a text file, one student per line:
 * nationalId,name,age,grade
 *
 * Course registrations are saved in the database only.
 */
public class FileStudentDAOImpl implements StudentDAO {

	private static final Logger logger = LogManager.getLogger(FileStudentDAOImpl.class);

	private static final String SEPARATOR = ",";

	private static final int FIELDS_COUNT = 4;

	// The path in the config file is relative to the Tomcat folder, because the
	// working folder of Tomcat can be a system folder without write access
	private final Path filePath = Paths
			.get(System.getProperty(ConfigKeys.SERVER_BASE_FOLDER, ConfigKeys.CURRENT_FOLDER))
			.resolve(ConfigLoader.getProperty(ConfigKeys.STUDENT_FILE_PATH));

	@Override
	public void addStudent(Student student) {

		logger.info("Saving student to file: {}", student.getNationalId());

		try {
			if (filePath.getParent() != null) {
				Files.createDirectories(filePath.getParent());
			}

			Files.write(filePath, Collections.singletonList(toLine(student)), StandardCharsets.UTF_8,
					StandardOpenOption.CREATE, StandardOpenOption.APPEND);

		} catch (IOException e) {
			logger.error("Failed to save student to file: {}", student.getNationalId(), e);
			throw new DataAccessException(ErrorMessage.FILE_ERROR, e);
		}

		logger.info("Student saved to file: {}", student.getNationalId());
	}

	@Override
	public boolean deleteStudent(String nationalId) {

		logger.info("Deleting student from file: {}", nationalId);

		List<Student> students = readAllStudents();
		Student student = findInList(students, nationalId);

		if (student == null) {
			logger.warn("Student not found in file: {}", nationalId);
			return false;
		}

		students.remove(student);
		writeAllStudents(students);
		logger.info("Student deleted from file: {}", nationalId);
		return true;
	}

	@Override
	public List<Student> getAllStudents() {

		List<Student> students = readAllStudents();
		logger.info("Retrieved {} students from file", students.size());
		return students;
	}

	@Override
	public boolean updateStudent(String nationalId, Student student) {

		logger.info("Updating student in file: {}", nationalId);

		List<Student> students = readAllStudents();
		Student oldStudent = findInList(students, nationalId);

		if (oldStudent == null) {
			logger.warn("Student not found in file: {}", nationalId);
			return false;
		}

		students.set(students.indexOf(oldStudent), student);
		writeAllStudents(students);

		logger.info("Student updated in file: {}", nationalId);
		return true;
	}

	@Override
	public Student findStudentByNationalId(String nationalId) {

		logger.debug("Searching for student in file: {}", nationalId);
		return findInList(readAllStudents(), nationalId);
	}

	/**
	 * The file keeps students only, so there are no registered courses here.
	 */
	@Override
	public List<Course> getCoursesByStudent(String nationalId) {
		logger.debug("Course registrations are not saved in the file: {}", nationalId);
		return new ArrayList<>();
	}

	/**
	 * Reads all students from the file, or returns an empty list if the file does
	 * not exist yet.
	 */
	private List<Student> readAllStudents() {

		List<Student> students = new ArrayList<>();

		if (Files.notExists(filePath)) {
			logger.debug("Students file does not exist yet: {}", filePath);
			return students;
		}

		try {
			for (String line : Files.readAllLines(filePath, StandardCharsets.UTF_8)) {
				if (!line.trim().isEmpty()) {
					students.add(toStudent(line));
				}
			}
		} catch (IOException | RuntimeException e) {
			// RuntimeException covers a broken line in the file (wrong number format)
			logger.error("Failed to read students file: {}", filePath, e);
			throw new DataAccessException(ErrorMessage.FILE_ERROR, e);
		}

		return students;
	}

	/**
	 * Replaces the file content with the given students.
	 */
	private void writeAllStudents(List<Student> students) {

		List<String> lines = new ArrayList<>();

		for (Student student : students) {
			lines.add(toLine(student));
		}

		try {
			Files.write(filePath, lines, StandardCharsets.UTF_8);
		} catch (IOException e) {
			logger.error("Failed to write students file: {}", filePath, e);
			throw new DataAccessException(ErrorMessage.FILE_ERROR, e);
		}
	}

	private Student findInList(List<Student> students, String nationalId) {

		for (Student student : students) {
			if (student.getNationalId().equals(nationalId)) {
				return student;
			}
		}
		return null;
	}

	/**
	 * Converts a student to one line of the file.
	 */
	private String toLine(Student student) {
		return student.getNationalId() + SEPARATOR + student.getName() + SEPARATOR + student.getAge() + SEPARATOR
				+ student.getGrade();
	}

	/**
	 * Converts one line of the file to a student.
	 */
	private Student toStudent(String line) {

		String[] data = line.split(SEPARATOR);

		if (data.length != FIELDS_COUNT) {
			throw new IllegalArgumentException("Invalid line in students file: " + line);
		}

		return new Student(data[0], data[1], Integer.parseInt(data[2]), Double.parseDouble(data[3]));
	}
}
