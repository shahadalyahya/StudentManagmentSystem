package com.studentmanagmentsystem.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagmentsystem.constants.ErrorMessage;
import com.studentmanagmentsystem.constants.db.Tables;
import com.studentmanagmentsystem.dao.StudentDAO;
import com.studentmanagmentsystem.model.Student;
import com.studentmanagmentsystem.util.DBConnection;

public class StudentDBDAOImpl implements StudentDAO {

	private static final Logger logger = LogManager.getLogger(StudentDBDAOImpl.class);

	@Override
	public void addStudent(Student student) {

		logger.info("Adding student with National ID: {}", student.getNationalId());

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

			logger.info("Student added successfully: {}", student.getNationalId());

		} catch (SQLException e) {
			logger.error("Error adding student with National ID: {}", student.getNationalId(), e);
			throw new RuntimeException(ErrorMessage.DATABASE_ERROR, e);
		}
	}

	@Override
	public boolean deleteStudent(String nationalId) {

		logger.info("Deleting student with National ID: {}", nationalId);

		String sql = "DELETE FROM " + Tables.Students.TABLE_NAME + " WHERE " + Tables.Students.NATIONAL_ID + " = ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql)) {

			statement.setString(1, nationalId);

			boolean deleted = statement.executeUpdate() > 0;

			if (deleted) {
				logger.info("Student deleted successfully: {}", nationalId);
			} else {
				logger.warn("Student not found for deletion: {}", nationalId);
			}

			return deleted;

		} catch (SQLException e) {
			logger.error("Error deleting student: {}", nationalId, e);
			throw new RuntimeException(ErrorMessage.DATABASE_ERROR, e);
		}
	}

	@Override
	public List<Student> getAllStudents() {

		logger.info("Retrieving all students from database");

		List<Student> students = new ArrayList<>();

		String sql = "SELECT * FROM " + Tables.Students.TABLE_NAME;

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql);
				ResultSet resultSet = statement.executeQuery()) {

			while (resultSet.next()) {

				Student student = new Student(resultSet.getString("nationalId"), resultSet.getString("studentName"),
						resultSet.getInt("age"), resultSet.getDouble("grade"));

				students.add(student);
			}

			logger.info("Retrieved {} students successfully", students.size());

		} catch (SQLException e) {
			logger.error("Error retrieving students from database", e);
			throw new RuntimeException(ErrorMessage.DATABASE_ERROR, e);
		}

		return students;
	}

	@Override
	public Student findStudentByNationalId(String nationalId) {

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
			logger.error("Error finding student: {}", nationalId, e);
			throw new RuntimeException(ErrorMessage.DATABASE_ERROR, e);
		}

		return null;
	}

	@Override
	public boolean updateStudent(String nationalId, Student updatedStudent) {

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
			logger.error("Error updating student: {}", nationalId, e);
			throw new RuntimeException(ErrorMessage.DATABASE_ERROR, e);
		}
	}
}
