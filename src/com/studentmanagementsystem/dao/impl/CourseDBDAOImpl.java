package com.studentmanagementsystem.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import com.studentmanagementsystem.constants.Messages.ErrorMessage;
import com.studentmanagementsystem.constants.db.Tables;
import com.studentmanagementsystem.constants.db.Tables.Students;
import com.studentmanagementsystem.dao.CourseDAO;
import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;
import com.studentmanagementsystem.config.DBConnection;

public class CourseDBDAOImpl implements CourseDAO {

	private static final Logger logger = LogManager.getLogger(CourseDBDAOImpl.class);
	
	@Override
	public void addCourse(Course course) throws SQLException{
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
			throw e;
		}
	}

	@Override
	public Course findCourseByCode(String courseCode) throws SQLException {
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
			throw e;
		}
		
	    logger.debug("Course not found: {}", courseCode);
		return null;
		
	}

	@Override
	public List<Course> getAllCourses() throws SQLException{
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
			throw e;
		}
		
	    logger.info("Successfully retrieved {} courses", courses.size());
		return courses;
	}

	@Override
	public Course updateCourse(String courseCode, String name) throws SQLException{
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
	        throw e ; 
	    }
	}

	@Override
	public void deleteCourse(String courseCode) throws SQLException {

	    logger.debug("Attempting to delete course: {}", courseCode);

	    String sqlEnrollment = "DELETE FROM "+ Tables.Enrollments.TABLE_NAME+ " WHERE " + Tables.Courses.COURSE_CODE + " = ?";

	    String sqlCourse = "DELETE FROM "+ Tables.Courses.TABLE_NAME+ " WHERE " + Tables.Courses.COURSE_CODE + " = ?";

	    try (Connection connection = DBConnection.getConnection()) {

	        connection.setAutoCommit(false);

	        try (PreparedStatement enrollmentStatement =
	                    connection.prepareStatement(sqlEnrollment);

	             PreparedStatement courseStatement =
	                    connection.prepareStatement(sqlCourse)) {

	            enrollmentStatement.setString(1, courseCode);
	            enrollmentStatement.executeUpdate();

	            courseStatement.setString(1, courseCode);

	            boolean deleted = courseStatement.executeUpdate() > 0;

	            if (!deleted) {
	                logger.warn("Course not found: {}", courseCode);
	                throw new RuntimeException(ErrorMessage.DATA_NOT_FOUND);
	            }

	            connection.commit();

	            logger.info("Course deleted successfully: {}", courseCode);

	        } catch (SQLException | RuntimeException e) {
	            connection.rollback();
	            throw e;
	        }
	    }
	}
	
	
	@Override
	public List<Student> retriveCourseStudents(String codeCourse) throws SQLException {
		List<Student> students = new ArrayList<Student>();
		String sql = "SELECT s.nationalId, s.studentName, s.age, s.grade " +
			    "FROM dbo." + Tables.Courses.TABLE_NAME + " c " +
			    "INNER JOIN dbo." + Tables.Enrollments.TABLE_NAME + " e " +
			    "ON c." + Tables.Courses.COURSE_CODE +
			    " = e." + Tables.Enrollments.COURSE_CODE + " " +
			    "LEFT JOIN dbo." + Tables.Students.TABLE_NAME + " s " +
			    "ON s." + Tables.Students.NATIONAL_ID +
			    " = e." + Tables.Enrollments.NATIONAL_ID + " " +
			    "WHERE c." + Tables.Courses.COURSE_CODE + " = ?";
		try(Connection connection = DBConnection.getConnection();
				PreparedStatement statment = connection.prepareStatement(sql) ){
			statment.setString(1,codeCourse);
			try (ResultSet resultSet = statment.executeQuery()) {
				while(resultSet.next()) {
					Student student = new Student(
							resultSet.getString("nationalId") , 
							resultSet.getString("studentName"),
							resultSet.getInt("age"),
							resultSet.getDouble("grade"));
					students.add(student);
				}
			}
		}catch(SQLException e) {
		    logger.error("Failed to retrieve course students", e);
		    throw e;
		} if (students.isEmpty()) {
	        logger.info("No students enrolled in course: {}", codeCourse);
	    } else {
	        logger.info("Retrieved {} students for course: {}", students.size(), codeCourse);
	    }
		
		return students;
	}

}
