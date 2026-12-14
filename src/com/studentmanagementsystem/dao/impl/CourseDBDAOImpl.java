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
import com.studentmanagementsystem.dao.CourseDAO;
import com.studentmanagementsystem.exception.DataAccessException;
import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;

/**
 * Saves courses in the SQL Server database using JDBC.
 */
public class CourseDBDAOImpl implements CourseDAO {

	private static final Logger logger = LogManager.getLogger(CourseDBDAOImpl.class);

	private static final String INSERT_COURSE = "INSERT INTO " + Tables.Courses.TABLE_NAME + " ("
			+ Tables.Courses.COURSE_CODE + ", " + Tables.Courses.COURSE_NAME + ") VALUES (?, ?)";

	private static final String SELECT_ALL_COURSES = "SELECT " + Tables.Courses.COURSE_CODE + ", "
			+ Tables.Courses.COURSE_NAME + " FROM " + Tables.Courses.TABLE_NAME;

	private static final String SELECT_COURSE_BY_CODE = SELECT_ALL_COURSES + " WHERE " + Tables.Courses.COURSE_CODE
			+ " = ?";

	private static final String UPDATE_COURSE = "UPDATE " + Tables.Courses.TABLE_NAME + " SET "
			+ Tables.Courses.COURSE_NAME + " = ? WHERE " + Tables.Courses.COURSE_CODE + " = ?";

	private static final String DELETE_COURSE_ENROLLMENTS = "DELETE FROM " + Tables.Enrollments.TABLE_NAME
			+ " WHERE " + Tables.Enrollments.COURSE_CODE + " = ?";

	private static final String DELETE_COURSE = "DELETE FROM " + Tables.Courses.TABLE_NAME + " WHERE "
			+ Tables.Courses.COURSE_CODE + " = ?";

	private static final String SELECT_STUDENTS_BY_COURSE = "SELECT s." + Tables.Students.NATIONAL_ID + ", s."
			+ Tables.Students.NAME + ", s." + Tables.Students.AGE + ", s." + Tables.Students.GRADE + " FROM "
			+ Tables.Students.TABLE_NAME + " s INNER JOIN " + Tables.Enrollments.TABLE_NAME + " e ON s."
			+ Tables.Students.NATIONAL_ID + " = e." + Tables.Enrollments.NATIONAL_ID + " WHERE e."
			+ Tables.Enrollments.COURSE_CODE + " = ? ORDER BY s." + Tables.Students.NATIONAL_ID;

	@Override
	public void addCourse(Course course) {

		logger.debug("Attempting to add course: {}", course.getCourseCode());

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(INSERT_COURSE)) {

			statement.setString(1, course.getCourseCode());
			statement.setString(2, course.getCourseName());
			statement.executeUpdate();

		} catch (SQLException e) {
			logger.error("Failed to add course: {}", course.getCourseCode(), e);
			throw new DataAccessException(ErrorMessage.DATABASE_ERROR, e);
		}

		logger.info("Course added successfully: {}", course.getCourseCode());
	}

	@Override
	public Course findCourseByCode(String courseCode) {

		logger.debug("Searching for course: {}", courseCode);

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_COURSE_BY_CODE)) {

			statement.setString(1, courseCode);

			try (ResultSet resultSet = statement.executeQuery()) {

				if (resultSet.next()) {
					logger.info("Course found successfully: {}", courseCode);
					return mapCourse(resultSet);
				}
			}

		} catch (SQLException e) {
			logger.error("Failed to find course: {}", courseCode, e);
			throw new DataAccessException(ErrorMessage.DATABASE_ERROR, e);
		}

		logger.debug("Course not found: {}", courseCode);
		return null;
	}

	@Override
	public List<Course> getAllCourses() {

		logger.debug("Retrieving all courses from database");

		List<Course> courses = new ArrayList<>();

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_ALL_COURSES);
				ResultSet resultSet = statement.executeQuery()) {

			while (resultSet.next()) {
				courses.add(mapCourse(resultSet));
			}

		} catch (SQLException e) {
			logger.error("Failed to retrieve courses from database", e);
			throw new DataAccessException(ErrorMessage.DATABASE_ERROR, e);
		}

		logger.info("Successfully retrieved {} courses", courses.size());
		return courses;
	}

	@Override
	public boolean updateCourse(String courseCode, String name) {

		logger.debug("Attempting to update course: {}", courseCode);

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(UPDATE_COURSE)) {

			statement.setString(1, name);
			statement.setString(2, courseCode);

			boolean updated = statement.executeUpdate() > 0;

			if (updated) {
				logger.info("Course updated successfully: {}", courseCode);
			} else {
				logger.warn("Course not found: {}", courseCode);
			}

			return updated;

		} catch (SQLException e) {
			logger.error("Failed to update course: {}", courseCode, e);
			throw new DataAccessException(ErrorMessage.DATABASE_ERROR, e);
		}
	}

	@Override
	public boolean deleteCourse(String courseCode) {

		logger.debug("Attempting to delete course: {}", courseCode);

		try (Connection connection = DBConnection.getConnection()) {

			// Both deletes run in one transaction: if one fails, nothing is deleted
			connection.setAutoCommit(false);

			try (PreparedStatement deleteEnrollments = connection.prepareStatement(DELETE_COURSE_ENROLLMENTS);
					PreparedStatement statement = connection.prepareStatement(DELETE_COURSE)) {

				// Registrations are deleted first because of the foreign key
				deleteEnrollments.setString(1, courseCode);
				deleteEnrollments.executeUpdate();

				statement.setString(1, courseCode);
				boolean deleted = statement.executeUpdate() > 0;

				connection.commit();

				if (deleted) {
					logger.info("Course deleted successfully: {}", courseCode);
				} else {
					logger.warn("Course not found: {}", courseCode);
				}

				return deleted;

			} catch (SQLException e) {
				connection.rollback();
				throw e;
			}

		} catch (SQLException e) {
			logger.error("Failed to delete course: {}", courseCode, e);
			throw new DataAccessException(ErrorMessage.DATABASE_ERROR, e);
		}
	}

	/**
	 * Creates a course from the current row of the result set
	 */
	@Override
	public List<Student> getStudentsByCourse(String courseCode) {

		logger.info("Retrieving students of course: {}", courseCode);

		List<Student> students = new ArrayList<>();

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_STUDENTS_BY_COURSE)) {

			statement.setString(1, courseCode);

			try (ResultSet resultSet = statement.executeQuery()) {
				while (resultSet.next()) {
					students.add(new Student(resultSet.getString(Tables.Students.NATIONAL_ID),
							resultSet.getString(Tables.Students.NAME), resultSet.getInt(Tables.Students.AGE),
							resultSet.getDouble(Tables.Students.GRADE)));
				}
			}

		} catch (SQLException e) {
			logger.error("Failed to retrieve students of course: {}", courseCode, e);
			throw new DataAccessException(ErrorMessage.DATABASE_ERROR, e);
		}

		logger.info("Retrieved {} students of course {}", students.size(), courseCode);
		return students;
	}

	/**
	 * Creates a course from the current row of the result set.
	 */
	private Course mapCourse(ResultSet resultSet) throws SQLException {

		return new Course(resultSet.getString(Tables.Courses.COURSE_CODE),
				resultSet.getString(Tables.Courses.COURSE_NAME));
	}
}
