package com.studentmanagmentsystem.controller;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.xml.bind.ValidationException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.studentmanagmentsystem.model.Course;
import com.studentmanagmentsystem.model.Student;
import com.studentmanagmentsystem.service.CourseService;

/**
 * Handles HTTP requests related to course management.
 * Provides endpoints for retrieving courses, course details,
 * and students enrolled in a specific course.
 */

public class CoursesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LogManager.getLogger(CoursesServlet.class);
    private final CourseService courseSr = new CourseService();
    private final Gson gson = new Gson();
    
    private final String GetAllStudentsPattern = "/";
    private final String GetDetailOfCourseByIDPattern = "/details";
    private final String GetAllStudentsInCoursePattern = "/students";

    
    
    /*--------------------------------------- GET Methods --------------------------------------- */

    /**
     * Handles HTTP GET requests and routes them to the
     * appropriate method based on the requested path.
     *
     * @param req the HTTP request
     * @param res the HTTP response
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = req.getPathInfo();
        logger.debug("Received GET request for path: {}", path);

        if (path == null || path.equals(GetAllStudentsPattern)) {
            getAllCourses(req, res);

        } else if (path.equals(GetDetailOfCourseByIDPattern)) {
            getCourseByCode(req, res);

        } else if (path.equals(GetAllStudentsInCoursePattern)) {
            getAllStudentInCourse(req, res);
            
        } else {
            logger.warn("Unsupported course endpoint: {}", path);
        }
    }

    /**
     * Retrieves all available courses and writes them
     * to the HTTP response in JSON format.
     *
     * @param req the HTTP request
     * @param res the HTTP response containing the courses
     * @throws IOException if an I/O error occurs
     */
    private void getAllCourses(HttpServletRequest req, HttpServletResponse res) throws IOException {

        logger.debug("Attempting to retrieve all courses in servlet");

        try {
            res.setContentType("application/json;charset=UTF-8");
            List<Course> courses = courseSr.getAllCourses();
            gson.toJson(courses, res.getWriter());
            logger.info("Successfully retrieved {} courses", courses.size());

        } catch (Exception e) {
            logger.error("Failed to retrieve all courses", e);
            gson.toJson(e.getMessage(), res.getWriter());
        }
    }

    /**
     * Retrieves a specific course using its unique course code
     * and writes its details to the response in JSON format.
     *
     * @param req the HTTP request containing the course code
     * @param res the HTTP response containing the course details
     * @throws IOException if an I/O error occurs
     */
    private void getCourseByCode(HttpServletRequest req, HttpServletResponse res) throws IOException {
        
    	String code = req.getParameter("code");
        logger.debug("Attempting to retrieve course in servlet: {}", code);

        try {
            Course course = courseSr.findCourseByCode(code);
            res.setContentType("application/json;charset=UTF-8");
            gson.toJson(course, res.getWriter());
            logger.info("Successfully retrieved course: {}", code);

        } catch (Exception e) {
            logger.error("Failed to retrieve course: {}", code, e);
            gson.toJson(e.getMessage(), res.getWriter());
        }
    }

    /**
     * Retrieves all students enrolled in a specific course
     * and writes them to the response in JSON format.
     *
     * @param req the HTTP request containing the course code
     * @param res the HTTP response containing enrolled students
     * @throws IOException if an I/O error occurs
     */
    private void getAllStudentInCourse(HttpServletRequest req, HttpServletResponse res) throws IOException {

        String code = req.getParameter("code");
        logger.debug("Attempting to retrieve students for course in servlet: {}", code);

        try {
            List<Student> students = courseSr.retriveCourseStudents(code);
            res.setContentType("application/json;charset=UTF-8");
            gson.toJson(students, res.getWriter());
            logger.info("Successfully retrieved {} students for course: {}",students.size(), code);

        } catch (Exception e) {
            logger.error("Failed to retrieve students for course: {}", code, e);
            gson.toJson(e.getMessage(), res.getWriter());
        }
    }
    
    
    /*--------------------------------------- POST Methods --------------------------------------- */
    
    /**
     * Handles POST requests to create a new course.
     *
     * @param req the HTTP request containing course data
     * @param res the HTTP response
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest req , HttpServletResponse res ) throws IOException {
    	
    	logger.debug("Attempting to add course in servlet");
    	
    	try {
    		res.setContentType("application/json;charset=UTF-8");
        	Course course = gson.fromJson(req.getReader(), Course.class);
        	courseSr.addCourse(course);
            res.setStatus(HttpServletResponse.SC_CREATED);
            gson.toJson(course, res.getWriter());
    	}catch(Exception e) {
            logger.error("Failed to add course: {}", e.getMessage());
            gson.toJson(e.getMessage(), res.getWriter());
    	}
    }
    
    
    /*--------------------------------------- Put Methods --------------------------------------- */
    
    /**
     * Handles PUT requests to update an existing course.
     * Retrieves the course code from the URL and the new name from the request body.
     * Returns a success or error response.
     */
    @Override
    protected void doPut(HttpServletRequest req , HttpServletResponse res) throws IOException{
    	logger.debug("Attempting to update course in servlet");
    	
    	try {
    		res.setContentType("application/json;charset=UTF-8");
    		String code = req.getParameter("code");
    		Course course = gson.fromJson(req.getReader(), Course.class);
    		courseSr.updateCourse(code, course.getCourseName());
            res.setStatus(HttpServletResponse.SC_OK);
            gson.toJson("Course updated successfully", res.getWriter());
    	}catch(Exception e) {
    		logger.error("Failed to update course: {}", e.getMessage());
    		 res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    		gson.toJson(e.getMessage(), res.getWriter());
    	}
    }
    
    
    /*--------------------------------------- Delete Methods --------------------------------------- */
    
    /**
     * Handles DELETE requests to remove an existing course by its code.
     * Returns a success or error response.
     */
    @Override
    protected void doDelete(HttpServletRequest req , HttpServletResponse res) throws IOException{
    	logger.debug("Attempting to delete course in servlet");
    	
    	try {
    		res.setContentType("application/json;charset=UTF-8");
    		String code = req.getParameter("code");
    		courseSr.deleteCourse(code);
            res.setStatus(HttpServletResponse.SC_OK);
            gson.toJson("Course deleted successfully", res.getWriter());
    	}catch(Exception e) {
    		logger.error("Failed to delete course: {}", e.getMessage());
    		 res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    		gson.toJson(e.getMessage(), res.getWriter());
    	}
    	
    }
}