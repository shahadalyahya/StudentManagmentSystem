package com.studentmanagmentsystem.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import com.studentmanagmentsystem.constants.ErrorMessage;
import com.studentmanagmentsystem.constants.db.Tables;
import com.studentmanagmentsystem.dao.CourseDAO;
import com.studentmanagmentsystem.model.Course;
import com.studentmanagmentsystem.util.DBConnection;

public class CourseDBDAOImpl implements CourseDAO {

	private static final Logger logger = LogManager.getLogger(CourseDBDAOImpl.class);
	
	@Override
	public void addCourse(Course course) {
		logger.debug("Attempting to add course: {}", course.getCourseCode());
		
		String sql = "INSERT INTO " + Tables.Courses.TABLE_NAME + " (" + Tables.Courses.COURSE_CODE + " , "
				+ Tables.Courses.COURSE_NAME + " ) " + " VALUES (?, ?)";
		
		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql)) {
			
			statement.setString(1, course.getCourseCode());
			statement.setString(2, course.getCourseName());
			statement.executeUpdate();
			
			logger.info("Course added successfully: {}", course.getCourseCode());
			
		} catch (SQLException e) {
			logger.error("Failed to add course: {}", course.getCourseCode(), e);
			throw new RuntimeException(ErrorMessage.DATABASE_ERROR, e);
		}
	}

	@Override
	public Course findCourseByCode(String courseCode) {
		logger.debug("Searching for course: {}", courseCode);
		
		String sql = "SELECT * FROM " + Tables.Courses.TABLE_NAME + " WHERE " + Tables.Courses.COURSE_CODE + " = ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql)) {

			statement.setString(1, courseCode);

			try (ResultSet resultSet = statement.executeQuery()) {

				if (resultSet.next()) {
					logger.info("Course found successfully: {}", courseCode);
					
					return new Course(resultSet.getString(Tables.Courses.COURSE_CODE), 
							resultSet.getString(Tables.Courses.COURSE_NAME));
				}
			}

		} catch (SQLException e) {
			logger.error("Failed to find course: {}", courseCode, e);
			throw new RuntimeException(ErrorMessage.DATABASE_ERROR, e);
		}
		
	    logger.debug("Course not found: {}", courseCode);
		return null;
		
	}

	@Override
	public List<Course> getAllCourses() {
		logger.debug("Retrieving all courses from database");
		List<Course> courses = new ArrayList<>();

		String sql = "SELECT * FROM " + Tables.Courses.TABLE_NAME;

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql);
				ResultSet resultSet = statement.executeQuery()) {

			while (resultSet.next()) {

				Course course = new Course(resultSet.getString(Tables.Courses.COURSE_CODE), 
						resultSet.getString(Tables.Courses.COURSE_NAME));

				courses.add(course);
			}


		} catch (SQLException e) {
	        logger.error("Failed to retrieve courses from database", e);
			throw new RuntimeException(ErrorMessage.DATABASE_ERROR, e);
		}
		
	    logger.info("Successfully retrieved {} courses", courses.size());
		return courses;
	}

	@Override
	public Course updateCourse(String courseCode, String name) {
	    logger.debug("Attempting to update course: {}", courseCode);

	    String sql = "UPDATE " + Tables.Courses.TABLE_NAME
	            + " SET " + Tables.Courses.COURSE_NAME + " = ?"
	            + " WHERE " + Tables.Courses.COURSE_CODE + " = ?";

	    try (Connection connection = DBConnection.getConnection();
	         PreparedStatement statement = connection.prepareStatement(sql)) {

	        statement.setString(1, name);
	        statement.setString(2, courseCode);

	        boolean updated = statement.executeUpdate() > 0;

	        if (!updated) {
	            logger.warn("Course not found: {}", courseCode);
	            
	            throw new RuntimeException(ErrorMessage.DATA_NOT_FOUND);
	        }
	        
	        logger.info("Course updated successfully: {}", courseCode);
	        
	        return new Course(courseCode, name);

	    } catch (SQLException e) {
	        logger.error("Failed to update course: {}", courseCode, e);
	        throw new RuntimeException(ErrorMessage.DATABASE_ERROR, e);
	    }
	}

	@Override
	public void deleteCourse(String courseCode) {
	    logger.debug("Attempting to delete course: {}", courseCode);

		String sql = "DELETE FROM "+Tables.Courses.TABLE_NAME+ " WHERE " + Tables.Courses.COURSE_CODE +
				" = ?";
		
		try(Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql))
		{
			
			statement.setString(1, courseCode);
			boolean deleted = statement.executeUpdate() > 0;
			
			if(!deleted) {
	            logger.warn("Course not found: {}", courseCode);
				throw new RuntimeException(ErrorMessage.DATA_NOT_FOUND);
			}
			
	        logger.info("Course deleted successfully: {}", courseCode);
			
		}catch(SQLException e) {
	        logger.error("Failed to delete course: {}", courseCode, e);
			throw new RuntimeException(ErrorMessage.DATABASE_ERROR, e);
		}
	}

}
