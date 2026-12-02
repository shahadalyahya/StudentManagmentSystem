package com.studentmanagmentsystem.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.studentmanagmentsystem.constants.ErrorMessage;
import com.studentmanagmentsystem.constants.db.Tables;
import com.studentmanagmentsystem.dao.CourseDAO;
import com.studentmanagmentsystem.model.Course;
import com.studentmanagmentsystem.model.Student;
import com.studentmanagmentsystem.util.DBConnection;

public class CourseDBDAOImpl implements CourseDAO {

	
	
	@Override
	public void addCourse(Course course) {
		String sql = "INSERT INTO " + Tables.Courses.TABLE_NAME + " (" + Tables.Courses.COURSE_CODE + " , "
				+ Tables.Courses.COURSE_NAME + " ) " + " VALUES (?, ?)";
		
		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql)) {
			
			statement.setString(1, course.getCourseCode());
			statement.setString(2, course.getCourseName());
			statement.executeUpdate();
			
		} catch (SQLException e) {
			throw new RuntimeException(ErrorMessage.DATABASE_ERROR, e);
		}
	}

	@Override
	public Course findCourseByCode(String courseCode) {
		
		String sql = "SELECT * FROM " + Tables.Courses.TABLE_NAME + " WHERE " + Tables.Courses.COURSE_CODE + " = ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql)) {

			statement.setString(1, courseCode);

			try (ResultSet resultSet = statement.executeQuery()) {

				if (resultSet.next()) {
					return new Course(resultSet.getString(Tables.Courses.COURSE_CODE), 
							resultSet.getString(Tables.Courses.COURSE_NAME));
				}
			}

		} catch (SQLException e) {
			throw new RuntimeException(ErrorMessage.DATABASE_ERROR, e);
		}

		return null;
		
	}

	@Override
	public List<Course> getAllCourses() {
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
			throw new RuntimeException(ErrorMessage.DATABASE_ERROR, e);
		}

		return courses;
	}

	@Override
	public Course updateCourse(String courseCode, String name) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void deleteCourse(String courseCode) {
		
		String sql = "DELETE FROM "+Tables.Courses.TABLE_NAME+ " WHERE " + Tables.Courses.COURSE_CODE +
				" = ?";
		
		try(Connection connection = DBConnection.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql))
		{
			
			statement.setString(1, courseCode);
			boolean deleted = statement.executeUpdate() > 0;
			
			if(!deleted) {
				throw new RuntimeException(ErrorMessage.DATA_NOT_FOUND);
			}
			
			
		}catch(SQLException e) {
			throw new RuntimeException(ErrorMessage.DATABASE_ERROR, e);
		}
	}

}
