package com.studentmanagmentsystem.controller;

import java.io.IOException;
import java.util.List;
import java.util.Collections;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.gson.Gson;

import com.studentmanagmentsystem.model.Course;
import com.studentmanagmentsystem.model.Student;
import com.studentmanagmentsystem.service.CourseService;

import com.studentmanagmentsystem.exception.CourseExceptionHandler;
import com.studentmanagmentsystem.exception.CourseExceptionHandler.ValidationException;

/**
 * Handles HTTP requests related to course management.
 */
public class CoursesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Logger logger = LogManager.getLogger(CoursesServlet.class);

    private final CourseService courseSr = new CourseService();
    private final Gson gson = new Gson();

    private static final String GET_ALL_COURSES_PATTERN = "/";
    private static final String GET_COURSE_DETAILS_PATTERN = "/details";
    private static final String GET_COURSE_STUDENTS_PATTERN = "/students";


    /*-------------------- GET Methods --------------------*/

    @Override
    protected void doGet(HttpServletRequest req,HttpServletResponse res) throws IOException {

        String path = req.getPathInfo();

        logger.debug("Received GET request for path: {}", path);

        if (path == null || path.equals(GET_ALL_COURSES_PATTERN)) {
            getAllCourses(req, res);

        } else if (path.equals(GET_COURSE_DETAILS_PATTERN)) {
            getCourseByCode(req, res);

        } else if (path.equals(GET_COURSE_STUDENTS_PATTERN)) {
            getAllStudentInCourse(req, res);

        } else {
            logger.warn("Unsupported course endpoint: {}", path);

            res.setContentType("application/json;charset=UTF-8");
            res.setStatus(HttpServletResponse.SC_NOT_FOUND);

            gson.toJson(Collections.singletonMap("message", "Endpoint not found"),res.getWriter());
        }
    }


    /**
     * Retrieves all available courses.
     */
    private void getAllCourses(HttpServletRequest req,HttpServletResponse res) throws IOException {

        logger.debug("Attempting to retrieve all courses in servlet");

        try {
            List<Course> courses = courseSr.getAllCourses();

            res.setContentType("application/json;charset=UTF-8");
            res.setStatus(HttpServletResponse.SC_OK);

            gson.toJson(courses, res.getWriter());

            logger.info("Successfully retrieved {} courses", courses.size());

        } catch (IOException e) {
            throw e;

        } catch (Exception e) {
            CourseExceptionHandler.handleException(e, res);
        }
    }


    /**
     * Retrieves a course by its unique course code.
     */
    private void getCourseByCode(HttpServletRequest req,HttpServletResponse res) throws IOException {

        String code = req.getParameter("code");

        logger.debug("Attempting to retrieve course in servlet: {}", code);

        try {
            Course course = courseSr.findCourseByCode(code);

            res.setContentType("application/json;charset=UTF-8");
            res.setStatus(HttpServletResponse.SC_OK);

            gson.toJson(course, res.getWriter());

            logger.info("Successfully retrieved course: {}", code);

        } catch (IOException e) {
            throw e;

        } catch (Exception e) {
            CourseExceptionHandler.handleException(e, res);
        }
    }


    /**
     * Retrieves all students enrolled in a specific course.
     */
    private void getAllStudentInCourse(HttpServletRequest req,HttpServletResponse res) throws IOException {

        String code = req.getParameter("code");

        logger.debug("Attempting to retrieve students for course: {}", code);

        try {
            List<Student> students = courseSr.retriveCourseStudents(code);

            res.setContentType("application/json;charset=UTF-8");
            res.setStatus(HttpServletResponse.SC_OK);

            gson.toJson(students, res.getWriter());

            logger.info("Successfully retrieved {} students for course: {}",students.size(), code);

        } catch (IOException e) {
            throw e;

        } catch (Exception e) {
            CourseExceptionHandler.handleException(e, res);
        }
    }


    /*-------------------- POST Methods --------------------*/

    /**
     * Creates a new course.
     */
    @Override
    protected void doPost(HttpServletRequest req,HttpServletResponse res) throws IOException {

        logger.debug("Attempting to add course in servlet");

        try {
            Course course = gson.fromJson(req.getReader(), Course.class);

            if (course == null) {
                throw new ValidationException("Course body is required");
            }

            courseSr.addCourse(course);

            res.setContentType("application/json;charset=UTF-8");
            res.setStatus(HttpServletResponse.SC_CREATED);

            gson.toJson(course, res.getWriter());

            logger.info("Successfully created course: {}",course.getCourseCode());

        } catch (IOException e) {
            throw e;

        } catch (Exception e) {
            CourseExceptionHandler.handleException(e, res);
        }
    }


    /*-------------------- PUT Methods --------------------*/

    /**
     * Updates an existing course.
     */
    @Override
    protected void doPut(HttpServletRequest req,HttpServletResponse res) throws IOException {

        logger.debug("Attempting to update course in servlet");

        try {
            String code = req.getParameter("code");

            Course course = gson.fromJson(req.getReader(), Course.class);

            if (course == null) {
                throw new ValidationException("Course body is required");
            }

            courseSr.updateCourse(code, course.getCourseName());

            res.setContentType("application/json;charset=UTF-8");
            res.setStatus(HttpServletResponse.SC_OK);

            gson.toJson("Course updated successfully", res.getWriter());

            logger.info("Successfully updated course: {}", code);

        } catch (IOException e) {
            throw e;

        } catch (Exception e) {
            CourseExceptionHandler.handleException(e, res);
        }
    }


    /*-------------------- DELETE Methods --------------------*/

    /**
     * Deletes an existing course.
     */
    @Override
    protected void doDelete(HttpServletRequest req,HttpServletResponse res) throws IOException {

        logger.debug("Attempting to delete course in servlet");

        try {
            String code = req.getParameter("code");

            courseSr.deleteCourse(code);

            res.setContentType("application/json;charset=UTF-8");
            res.setStatus(HttpServletResponse.SC_OK);

            gson.toJson("Course deleted successfully", res.getWriter());

            logger.info("Successfully deleted course: {}", code);

        } catch (IOException e) {
            throw e;

        } catch (Exception e) {
            CourseExceptionHandler.handleException(e, res);
        }
    }
}