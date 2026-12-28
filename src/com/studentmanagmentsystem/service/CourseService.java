package com.studentmanagmentsystem.service;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagmentsystem.constants.ErrorMessage;
import com.studentmanagmentsystem.dao.CourseDAO;
import com.studentmanagmentsystem.dao.impl.CourseDBDAOImpl;
import com.studentmanagmentsystem.model.Course;
import com.studentmanagmentsystem.model.Student;
import com.studentmanagmentsystem.validation.CourseValidation;

import com.studentmanagmentsystem.exception.CourseExceptionHandler.CourseNotFoundException;
import com.studentmanagmentsystem.exception.CourseExceptionHandler.DuplicateCourseException;
import com.studentmanagmentsystem.exception.CourseExceptionHandler.ValidationException;

public class CourseService {

    private static final Logger logger = LogManager.getLogger(CourseService.class);

    private final CourseDAO courseDAO = new CourseDBDAOImpl();

    public void addCourse(Course course) throws Exception {

        logger.debug("Starting course addition");

        CourseValidation.validateCourse(course);

        if (courseDAO.findCourseByCode(course.getCourseCode()) != null) {
            logger.warn("Cannot add course. Course already exists: {}", course.getCourseCode());
            throw new DuplicateCourseException(ErrorMessage.DATA_ALREADY_EXISTS);
        }

        courseDAO.addCourse(course);

        logger.info("Course added successfully: {}",course.getCourseCode());
    }


    public List<Course> getAllCourses() throws Exception {

        logger.debug("Retrieving all courses");

        List<Course> courses = courseDAO.getAllCourses();

        logger.info("Retrieved {} courses successfully", courses.size());

        return courses;
    }


    public Course findCourseByCode(String courseCode) throws Exception {

        CourseValidation.validateCourseCode(courseCode);

        logger.debug("Searching for course: {}", courseCode);

        Course course = courseDAO.findCourseByCode(courseCode);

        if (course == null) {

            logger.warn("Course not found: {}", courseCode);

            throw new CourseNotFoundException("Course not found");
        }

        logger.info("Course retrieved successfully: {}", courseCode);

        return course;
    }


    public void updateCourse(String courseCode, String name) throws Exception {

        logger.debug("Attempting to update course: {}", courseCode);

        findCourseByCode(courseCode);

        if (name == null || name.trim().isEmpty()) {

            throw new ValidationException("Course name is required");
        }

        courseDAO.updateCourse(courseCode, name);

        logger.info("Course updated successfully: {}", courseCode);
    }


    public void deleteCourse(String courseCode) throws Exception {

        logger.debug("Attempting to delete course: {}", courseCode);

        findCourseByCode(courseCode);

        courseDAO.deleteCourse(courseCode);

        logger.info("Course deleted successfully: {}", courseCode);
    }


    public List<Student> retriveCourseStudents(String courseCode) throws Exception {

        logger.debug("Retrieving students for course: {}", courseCode);

        findCourseByCode(courseCode);

        List<Student> students = courseDAO.retriveCourseStudents(courseCode);

        logger.info("Retrieved {} students for course: {}", students.size(), courseCode);

        return students;
    }
}