package com.studentmanagementsystem.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagementsystem.constants.Messages.ErrorMessage;
import com.studentmanagementsystem.constants.db.Tables;
import com.studentmanagementsystem.dao.StudentDAO;
import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;
import com.studentmanagementsystem.config.DBConnection;

public class StudentDBDAOImpl implements StudentDAO {

	private static final Logger logger = LogManager.getLogger(StudentDBDAOImpl.class);

	@Override
	public void addStudent(Student student) throws Exception {

		logger.info("Attempting to add student to database: {}", student.getNationalId());
		String sql = "INSERT INTO " + Tables.Students.TABLE_NAME + " (" + Tables.Students.NATIONAL_ID + ", "
				+ Tables.Students.NAME + ", " + Tables.Students.AGE + ", " + Tables.Students.GRADE + ")"
				+ " VALUES (?, ?, ?, ?)";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql)) {

			statement.setString(1, student.getNationalId());
			statement.setString(2, student.getName());
			statement.setInt(3, student.getAge());
			statement.setDouble(4, student.getGrade());

			statement.executeUpdate();

			logger.info("Student successfully inserted into database: {}", student.getNationalId());
		} catch (SQLException e) {
			throw e;
		}
	}

	@Override
	public boolean deleteStudent(String nationalId) throws SQLException {

		logger.info("Deleting student with National ID: {}", nationalId);

		String deleteEnrollment = "DELETE FROM " + Tables.Enrollments.TABLE_NAME + " WHERE "
				+ Tables.Enrollments.NATIONAL_ID + " = ?";

		String deleteStudent = "DELETE FROM " + Tables.Students.TABLE_NAME + " WHERE " + Tables.Students.NATIONAL_ID
				+ " = ?";

		try (Connection connection = DBConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {

				try (PreparedStatement enrollmentStatement = connection.prepareStatement(deleteEnrollment)) {

					enrollmentStatement.setString(1, nationalId);
					enrollmentStatement.executeUpdate();
				}

				try (PreparedStatement studentStatement = connection.prepareStatement(deleteStudent)) {

					studentStatement.setString(1, nationalId);

					boolean deleted = studentStatement.executeUpdate() > 0;

					if (deleted) {
						connection.commit();
						logger.info("Student deleted successfully: {}", nationalId);
					} else {
						logger.warn("Student not found for deletion: {}", nationalId);
					}

					return deleted;
				}

			} catch (SQLException e) {
				throw e;
			}
		}
	}

	@Override
	public List<Student> getAllStudents() throws SQLException {

		logger.info("Retrieving all students from database");

		List<Student> students = new ArrayList<>();

		String sql = "SELECT * FROM " + Tables.Students.TABLE_NAME;

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql);
				ResultSet resultSet = statement.executeQuery()) {

			while (resultSet.next()) {

				Student student = new Student(resultSet.getString(Tables.Students.NATIONAL_ID),
						resultSet.getString(Tables.Students.NAME), resultSet.getInt(Tables.Students.AGE),
						resultSet.getDouble(Tables.Students.GRADE));

				students.add(student);
			}

			logger.info("Retrieved {} students successfully", students.size());

		} catch (SQLException e) {
			throw e;
		}
		return students;
	}

	@Override
	public Student findStudentByNationalId(String nationalId) throws SQLException {

		logger.info("Searching for student with National ID: {}", nationalId);

		String sql = "SELECT * FROM " + Tables.Students.TABLE_NAME + " WHERE " + Tables.Students.NATIONAL_ID + " = ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql)) {

			statement.setString(1, nationalId);

			try (ResultSet resultSet = statement.executeQuery()) {

				if (resultSet.next()) {

					logger.info("Student found: {}", nationalId);

					return new Student(resultSet.getString("nationalId"), resultSet.getString("studentName"),
							resultSet.getInt("age"), resultSet.getDouble("grade"));
				}
			}

			logger.warn("Student not found: {}", nationalId);

		} catch (SQLException e) {
			throw e;
		}

		return null;
	}

	@Override
	public boolean updateStudent(String nationalId, Student updatedStudent) throws SQLException {

		logger.info("Updating student with National ID: {}", nationalId);

		String sql = "UPDATE " + Tables.Students.TABLE_NAME + " SET " + Tables.Students.NAME + " = ?, "
				+ Tables.Students.AGE + " = ?, " + Tables.Students.GRADE + " = ? WHERE " + Tables.Students.NATIONAL_ID
				+ " = ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql)) {

			statement.setString(1, updatedStudent.getName());
			statement.setInt(2, updatedStudent.getAge());
			statement.setDouble(3, updatedStudent.getGrade());
			statement.setString(4, nationalId);

			boolean updated = statement.executeUpdate() > 0;

			if (updated) {
				logger.info("Student updated successfully: {}", nationalId);
			} else {
				logger.warn("Student not found for update: {}", nationalId);
			}

			return updated;

		} catch (SQLException e) {
			throw e;
		}
	}

	@Override
	public List<Course> getStudentCourses(String nationalId) throws Exception {

		logger.info("Retrieving courses for student: {}", nationalId);

		List<Course> courses = new ArrayList<>();

		String sql = "SELECT c." + Tables.Courses.COURSE_CODE + ", " + "c." + Tables.Courses.COURSE_NAME + " FROM "
				+ Tables.Courses.TABLE_NAME + " c" + " INNER JOIN " + Tables.Enrollments.TABLE_NAME + " e" + " ON c."
				+ Tables.Courses.COURSE_CODE + " = e." + Tables.Enrollments.COURSE_CODE + " WHERE e."
				+ Tables.Enrollments.NATIONAL_ID + " = ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql)) {

			statement.setString(1, nationalId);

			try (ResultSet resultSet = statement.executeQuery()) {

				while (resultSet.next()) {

					Course course = new Course(resultSet.getString(Tables.Courses.COURSE_CODE),
							resultSet.getString(Tables.Courses.COURSE_NAME));

					courses.add(course);
				}

				logger.info("Retrieved {} courses for student: {}", courses.size(), nationalId);
			}

		} catch (SQLException e) {
			logger.error("Failed to retrieve courses for student: {}", nationalId, e);
			throw e;
		}

		return courses;
	}
}