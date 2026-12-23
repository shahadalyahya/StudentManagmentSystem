package com.studentmanagementsystem.controller;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.gson.JsonParseException;
import com.studentmanagementsystem.constants.Messages.ErrorMessage;
import com.studentmanagementsystem.constants.Messages.SuccessMessage;
import com.studentmanagementsystem.exception.DataAccessException;
import com.studentmanagementsystem.exception.ValidationException;
import com.studentmanagementsystem.model.Course;
import com.studentmanagementsystem.model.Student;
import com.studentmanagementsystem.service.CourseService;
import com.studentmanagementsystem.util.WebUtil;

/**
 * JSON API for courses:
 *
 * <pre>
 * GET    /courses                       all courses
 * GET    /courses/{courseCode}          one course
 * GET    /courses/{courseCode}/students the students registered in the course
 * POST   /courses                       add a course
 * PUT    /courses/{courseCode}          update the course name
 * DELETE /courses/{courseCode}          delete a course
 * </pre>
 */
@WebServlet("/courses/*")
public class CourseServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = LogManager.getLogger(CourseServlet.class);

	private static final String STUDENTS_PATH = "students";

	private final CourseService courseService = new CourseService();

	/**
	 * Handles the errors of all requests in one place, then each doXxx method
	 * handles the success case only.
	 */
	@Override
	protected void service(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		logger.debug("{} {}", request.getMethod(), request.getRequestURI());

		try {
			super.service(request, response);
		} catch (ValidationException e) {
			logger.warn("Course request rejected: {}", e.getMessage());
			WebUtil.writeError(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
		} catch (JsonParseException e) {
			logger.warn("Invalid JSON in course request: {}", e.getMessage());
			WebUtil.writeError(response, HttpServletResponse.SC_BAD_REQUEST, ErrorMessage.INVALID_JSON);
		} catch (DataAccessException e) {
			// Already logged in the DAO layer
			WebUtil.writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
		} catch (RuntimeException e) {
			logger.error("Unexpected error in course request", e);
			WebUtil.writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, ErrorMessage.UNEXPECTED_ERROR);
		}
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
		String[] parts = WebUtil.getPathParts(request);

		if (parts.length == 0) {
			WebUtil.writeJson(response, HttpServletResponse.SC_OK, courseService.getAllCourses());
		} else if (parts.length == 1) {
			getCourse(response, parts[0]);
		} else if (parts.length == 2 && parts[1].equals(STUDENTS_PATH)) {
			getCourseStudents(response, parts[0]);
		} else {
			writeInvalidPath(request, response);
		}
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
		if (WebUtil.getPathParts(request).length != 0) {
			writeInvalidPath(request, response);
			return;
		}

		Course course = readCourse(request);
		courseService.addCourse(course);

		logger.info("Course added: {}", course.getCourseCode());
		WebUtil.writeMessage(response, HttpServletResponse.SC_CREATED, SuccessMessage.COURSE_ADDED);
	}

	@Override
	protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
		String[] parts = WebUtil.getPathParts(request);

		if (parts.length != 1) {
			writeInvalidPath(request, response);
			return;
		}

		String courseCode = parts[0];
		Course course = readCourse(request);

		if (courseService.updateCourse(courseCode, course.getCourseName())) {
			logger.info("Course updated: {}", courseCode);
			WebUtil.writeMessage(response, HttpServletResponse.SC_OK, SuccessMessage.COURSE_UPDATED);
		} else {
			writeNotFound(response, courseCode);
		}
	}

	@Override
	protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
		String[] parts = WebUtil.getPathParts(request);

		if (parts.length != 1) {
			writeInvalidPath(request, response);
			return;
		}

		String courseCode = parts[0];

		if (courseService.deleteCourse(courseCode)) {
			logger.info("Course deleted: {}", courseCode);
			WebUtil.writeMessage(response, HttpServletResponse.SC_OK, SuccessMessage.COURSE_DELETED);
		} else {
			writeNotFound(response, courseCode);
		}
	}

	private void getCourse(HttpServletResponse response, String courseCode) throws IOException {
		Course course = courseService.findCourseByCode(courseCode);

		if (course == null) {
			writeNotFound(response, courseCode);
			return;
		}

		WebUtil.writeJson(response, HttpServletResponse.SC_OK, course);
	}

	private void getCourseStudents(HttpServletResponse response, String courseCode) throws IOException {
		if (courseService.findCourseByCode(courseCode) == null) {
			writeNotFound(response, courseCode);
			return;
		}

		List<Student> students = courseService.getStudentsByCourse(courseCode);
		WebUtil.writeJson(response, HttpServletResponse.SC_OK, students);
	}

	/**
	 * Reads the course from the JSON body, or throws ValidationException if the
	 * body is empty.
	 */
	private Course readCourse(HttpServletRequest request) throws IOException {
		Course course = WebUtil.readJson(request, Course.class);

		if (course == null) {
			throw new ValidationException(ErrorMessage.REQUEST_BODY_REQUIRED);
		}

		return course;
	}

	private void writeNotFound(HttpServletResponse response, String courseCode) throws IOException {
		logger.warn("Course not found: {}", courseCode);
		WebUtil.writeError(response, HttpServletResponse.SC_NOT_FOUND, ErrorMessage.DATA_NOT_FOUND);
	}

	private void writeInvalidPath(HttpServletRequest request, HttpServletResponse response) throws IOException {
		logger.warn("Invalid course path: {} {}", request.getMethod(), request.getRequestURI());
		WebUtil.writeError(response, HttpServletResponse.SC_NOT_FOUND, ErrorMessage.INVALID_PATH);
	}
}
