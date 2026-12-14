package com.studentmanagementsystem.dao;

import java.sql.SQLException;
import java.util.List;

import com.studentmanagementsystem.constants.db.Tables.Students;
import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;

public interface CourseDAO {

    /**
     * Adds a new course
     * @param course the course to be added
     * @throws Exception 
     */
	void addCourse(Course course) throws SQLException;

    /**
     * Finds a course using its unique course code
     *
     * @param courseCode the unique code of the course
     * @return the matching course, or null if not found
     */
	Course findCourseByCode(String courseCode) throws SQLException ;

    /**
     * Retrieves all available courses
     *
     * @return a list containing all courses
     */
	List<Course> getAllCourses() throws Exception ;
	
	
	Course updateCourse(String courseCode , String name) throws SQLException ;
	
	void deleteCourse(String courseCode) throws SQLException ;
	
	List<Student> retriveCourseStudents(String codeCourse) throws SQLException;
}
