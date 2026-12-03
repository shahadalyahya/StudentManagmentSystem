package com.studentmanagmentsystem.dao;

import java.sql.SQLException;
import java.util.List;
import com.studentmanagmentsystem.model.Course;

public interface CourseDAO {

    /**
     * Adds a new course
     * @param course the course to be added
     * @throws Exception 
     */
	void addCourse(Course course) throws Exception;

    /**
     * Finds a course using its unique course code
     *
     * @param courseCode the unique code of the course
     * @return the matching course, or null if not found
     */
	Course findCourseByCode(String courseCode) throws Exception ;

    /**
     * Retrieves all available courses
     *
     * @return a list containing all courses
     */
	List<Course> getAllCourses() throws Exception ;
	
	
	Course updateCourse(String courseCode , String name) throws Exception ;
	
	void deleteCourse(String courseCode) throws Exception ;
}
