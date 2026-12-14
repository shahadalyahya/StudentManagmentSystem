package com.studentmanagementsystem.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagementsystem.config.DBConnection;
import com.studentmanagementsystem.constants.Messages.ErrorMessage;
import com.studentmanagementsystem.constants.db.Tables;
import com.studentmanagementsystem.dao.StudentDAO;
import com.studentmanagementsystem.exception.DataAccessException;
import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;

/**
 * Saves students in the SQL Server database using JDBC.
 */
public class StudentDBDAOImpl implements StudentDAO {

	private static final Logger logger = LogManager.getLogger(StudentDBDAOImpl.class);

	private static final String INSERT_STUDENT = "INSERT INTO " + Tables.Students.TABLE_NAME + " ("
			+ Tables.Students.NATIONAL_ID + ", " + Tables.Students.NAME + ", " + Tables.Students.AGE + ", "
			+ Tables.Students.GRADE + ") VALUES (?, ?, ?, ?)";

	private static final String DELETE_STUDENT = "DELETE FROM " + Tables.Students.TABLE_NAME + " WHERE "
			+ Tables.Students.NATIONAL_ID + " = ?";

	private static final String SELECT_STUDENTS = "SELECT " + Tables.Students.NATIONAL_ID + ", "
			+ Tables.Students.NAME + ", " + Tables.Students.AGE + ", " + Tables.Students.GRADE + " FROM "
			+ Tables.Students.TABLE_NAME;

	private static final String SELECT_ALL_STUDENTS = SELECT_STUDENTS + " ORDER BY " + Tables.Students.NATIONAL_ID;

	private static final String SELECT_STUDENT_BY_ID = SELECT_STUDENTS + " WHERE " + Tables.Students.NATIONAL_ID
			+ " = ?";

	private static final String SELECT_COURSES_BY_STUDENT = "SELECT c." + Tables.Courses.COURSE_CODE + ", c."
			+ Tables.Courses.COURSE_NAME + " FROM " + Tables.Courses.TABLE_NAME + " c INNER JOIN "
			+ Tables.Enrollments.TABLE_NAME + " e ON c." + Tables.Courses.COURSE_CODE + " = e."
			+ Tables.Enrollments.COURSE_CODE + " WHERE e." + Tables.Enrollments.NATIONAL_ID + " = ? ORDER BY c."
			+ Tables.Courses.COURSE_CODE;

	private static final String UPDATE_STUDENT = "UPDATE " + Tables.Students.TABLE_NAME + " SET "
			+ Tables.Students.NAME + " = ?, " + Tables.Students.AGE + " = ?, " + Tables.Students.GRADE + " = ? WHERE "
			+ Tables.Students.NATIONAL_ID + " = ?";

	private static final String DELETE_STUDENT_ENROLLMENTS = "DELETE FROM " + Tables.Enrollments.TABLE_NAME
			+ " WHERE " + Tables.Enrollments.NATIONAL_ID + " = ?";

	@Override
	public void addStudent(Student student) {

		logger.info("Adding student with National ID: {}", student.getNationalId());

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(INSERT_STUDENT)) {

			statement.setString(1, student.getNationalId());
			statement.setString(2, student.getName());
			statement.setInt(3, student.getAge());
			statement.setDouble(4, student.getGrade());

			statement.executeUpdate();

		} catch (SQLException e) {
			logger.error("Failed to add student: {}", student.getNationalId(), e);
			throw new DataAccessException(ErrorMessage.DATABASE_ERROR, e);
		}

		logger.info("Student added successfully: {}", student.getNationalId());
	}

	@Override
	public boolean deleteStudent(String nationalId) {

		logger.info("Deleting student with National ID: {}", nationalId);

		try (Connection connection = DBConnection.getConnection()) {

			// Both deletes run in one transaction: if one fails, nothing is deleted
			connection.setAutoCommit(false);

			try (PreparedStatement deleteEnrollments = connection.prepareStatement(DELETE_STUDENT_ENROLLMENTS);
					PreparedStatement statement = connection.prepareStatement(DELETE_STUDENT)) {

				// Registrations are deleted first because of the foreign key
				deleteEnrollments.setString(1, nationalId);
				deleteEnrollments.executeUpdate();

				statement.setString(1, nationalId);
				boolean deleted = statement.executeUpdate() > 0;

				connection.commit();

				if (deleted) {
					logger.info("Student deleted successfully: {}", nationalId);
				} else {
					logger.warn("Student not found for deletion: {}", nationalId);
				}

				return deleted;

			} catch (SQLException e) {
				connection.rollback();
				throw e;
			}

		} catch (SQLException e) {
			logger.error("Failed to delete student: {}", nationalId, e);
			throw new DataAccessException(ErrorMessage.DATABASE_ERROR, e);
		}
	}

	@Override
	public List<Student> getAllStudents() {

		logger.info("Retrieving all students from database");

		List<Student> students = new ArrayList<>();

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_ALL_STUDENTS);
				ResultSet resultSet = statement.executeQuery()) {

			while (resultSet.next()) {
				students.add(mapStudent(resultSet));
			}

		} catch (SQLException e) {
			logger.error("Failed to retrieve students", e);
			throw new DataAccessException(ErrorMessage.DATABASE_ERROR, e);
		}

		logger.info("Retrieved {} students successfully", students.size());
		return students;
	}

	@Override
	public Student findStudentByNationalId(String nationalId) {

		logger.info("Searching for student with National ID: {}", nationalId);

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_STUDENT_BY_ID)) {

			statement.setString(1, nationalId);

			try (ResultSet resultSet = statement.executeQuery()) {

				if (resultSet.next()) {
					logger.info("Student found: {}", nationalId);
					return mapStudent(resultSet);
				}
			}

		} catch (SQLException e) {
			logger.error("Failed to find student: {}", nationalId, e);
			throw new DataAccessException(ErrorMessage.DATABASE_ERROR, e);
		}

		logger.warn("Student not found: {}", nationalId);
		return null;
	}

	@Override
	public boolean updateStudent(String nationalId, Student updatedStudent) {

		logger.info("Updating student with National ID: {}", nationalId);

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(UPDATE_STUDENT)) {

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
			logger.error("Failed to update student: {}", nationalId, e);
			throw new DataAccessException(ErrorMessage.DATABASE_ERROR, e);
		}
	}

	@Override
	public List<Course> getCoursesByStudent(String nationalId) {

		logger.info("Retrieving courses of student: {}", nationalId);

		List<Course> courses = new ArrayList<>();

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_COURSES_BY_STUDENT)) {

			statement.setString(1, nationalId);

			try (ResultSet resultSet = statement.executeQuery()) {
				while (resultSet.next()) {
					courses.add(new Course(resultSet.getString(Tables.Courses.COURSE_CODE),
							resultSet.getString(Tables.Courses.COURSE_NAME)));
				}
			}

		} catch (SQLException e) {
			logger.error("Failed to retrieve courses of student: {}", nationalId, e);
			throw new DataAccessException(ErrorMessage.DATABASE_ERROR, e);
		}

		logger.info("Retrieved {} courses of student {}", courses.size(), nationalId);
		return courses;
	}

	/**
	 * Creates a student from the current row of the result set.
	 */
	private Student mapStudent(ResultSet resultSet) throws SQLException {
		return new Student(resultSet.getString(Tables.Students.NATIONAL_ID), resultSet.getString(Tables.Students.NAME),
				resultSet.getInt(Tables.Students.AGE), resultSet.getDouble(Tables.Students.GRADE));
	}
}
