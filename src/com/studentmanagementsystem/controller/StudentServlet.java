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
import com.studentmanagementsystem.service.StudentService;
import com.studentmanagementsystem.util.WebUtil;

/**
 * JSON API for students:
 *
 * <pre>
 * GET    /students                      all students
 * GET    /students/{nationalId}         one student
 * GET    /students/{nationalId}/courses the student's courses
 * POST   /students                      add a student
 * PUT    /students/{nationalId}         update name, age and grade
 * DELETE /students/{nationalId}         delete a student
 * </pre>
 */
@WebServlet("/students/*")
public class StudentServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = LogManager.getLogger(StudentServlet.class);

	private static final String COURSES_PATH = "courses";

	private final StudentService studentService = new StudentService();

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
			logger.warn("Student request rejected: {}", e.getMessage());
			WebUtil.writeError(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
		} catch (JsonParseException e) {
			logger.warn("Invalid JSON in student request: {}", e.getMessage());
			WebUtil.writeError(response, HttpServletResponse.SC_BAD_REQUEST, ErrorMessage.INVALID_JSON);
		} catch (DataAccessException e) {
			// Already logged in the DAO layer
			WebUtil.writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
		} catch (RuntimeException e) {
			logger.error("Unexpected error in student request", e);
			WebUtil.writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, ErrorMessage.UNEXPECTED_ERROR);
		}
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
		String[] parts = WebUtil.getPathParts(request);

		if (parts.length == 0) {
			WebUtil.writeJson(response, HttpServletResponse.SC_OK, studentService.getAllStudents());
		} else if (parts.length == 1) {
			getStudent(response, parts[0]);
		} else if (parts.length == 2 && parts[1].equals(COURSES_PATH)) {
			getStudentCourses(response, parts[0]);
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

		Student student = readStudent(request);

		if (studentService.addStudent(student)) {
			logger.info("Student added: {}", student.getNationalId());
			WebUtil.writeMessage(response, HttpServletResponse.SC_CREATED, SuccessMessage.STUDENT_ADDED);
		} else {
			WebUtil.writeMessage(response, HttpServletResponse.SC_CREATED, SuccessMessage.STUDENT_SAVED_TO_FILE);
		}
	}

	@Override
	protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
		String[] parts = WebUtil.getPathParts(request);

		if (parts.length != 1) {
			writeInvalidPath(request, response);
			return;
		}

		String nationalId = parts[0];
		Student student = readStudent(request);

		if (studentService.updateStudent(nationalId, student.getName(), student.getAge(), student.getGrade())) {
			logger.info("Student updated: {}", nationalId);
			WebUtil.writeMessage(response, HttpServletResponse.SC_OK, SuccessMessage.STUDENT_UPDATED);
		} else {
			writeNotFound(response, nationalId);
		}
	}

	@Override
	protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
		String[] parts = WebUtil.getPathParts(request);

		if (parts.length != 1) {
			writeInvalidPath(request, response);
			return;
		}

		String nationalId = parts[0];

		if (studentService.deleteStudent(nationalId)) {
			logger.info("Student deleted: {}", nationalId);
			WebUtil.writeMessage(response, HttpServletResponse.SC_OK, SuccessMessage.STUDENT_DELETED);
		} else {
			writeNotFound(response, nationalId);
		}
	}

	private void getStudent(HttpServletResponse response, String nationalId) throws IOException {
		Student student = studentService.findStudentByNationalId(nationalId);

		if (student == null) {
			writeNotFound(response, nationalId);
			return;
		}

		WebUtil.writeJson(response, HttpServletResponse.SC_OK, student);
	}

	private void getStudentCourses(HttpServletResponse response, String nationalId) throws IOException {
		if (studentService.findStudentByNationalId(nationalId) == null) {
			writeNotFound(response, nationalId);
			return;
		}

		List<Course> courses = studentService.getStudentCourses(nationalId);
		WebUtil.writeJson(response, HttpServletResponse.SC_OK, courses);
	}

	/**
	 * Reads the student from the JSON body, or throws ValidationException if the
	 * body is empty.
	 */
	private Student readStudent(HttpServletRequest request) throws IOException {
		Student student = WebUtil.readJson(request, Student.class);

		if (student == null) {
			throw new ValidationException(ErrorMessage.REQUEST_BODY_REQUIRED);
		}

		return student;
	}

	private void writeNotFound(HttpServletResponse response, String nationalId) throws IOException {
		logger.warn("Student not found: {}", nationalId);
		WebUtil.writeError(response, HttpServletResponse.SC_NOT_FOUND, ErrorMessage.DATA_NOT_FOUND);
	}

	private void writeInvalidPath(HttpServletRequest request, HttpServletResponse response) throws IOException {
		logger.warn("Invalid student path: {} {}", request.getMethod(), request.getRequestURI());
		WebUtil.writeError(response, HttpServletResponse.SC_NOT_FOUND, ErrorMessage.INVALID_PATH);
	}
}
