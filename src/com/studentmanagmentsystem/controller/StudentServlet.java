package com.studentmanagmentsystem.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.gson.Gson;
import com.studentmanagmentsystem.model.Course;
import com.studentmanagmentsystem.model.Student;
import com.studentmanagmentsystem.service.StudentService;

public class StudentServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private StudentService studentService = new StudentService();
	private static final Gson gson = new Gson();
	private static final Logger logger = LogManager.getLogger(StudentServlet.class);

	/**
	 * Initializes the servlet when it is first loaded
	 */
	@Override
	public void init() throws ServletException {
		System.out.println("StudentServlet Initialized!");
	}

	/**
	 * Processes GET requests for retrieving student data based on the requested URL
	 * path
	 *
	 * @param request  the HTTP request
	 * @param response the HTTP response
	 * @throws IOException if an I/O error occurs
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		String path = request.getPathInfo();
		logger.debug("Received GET request for path: {}", path);

		try {

			if (path == null || path.equals("/")) {

				getAllStudents(request, response);

			} else if (path.equals("/courses")) {

				getStudentCourses(request, response);

			} else if (path.equals("/find")) {

				getStudentByNationalId(request, response);

			} else {
				logger.warn("Unsupported student endpoint: {}", path);
				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				response.getWriter().write("{\"error\":\"Invalid request path\"}");
			}

		} catch (IllegalArgumentException e) {

			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().write("{\"error\":\"Invalid national ID\"}");

		} catch (Exception e) {

			logger.error("Failed to retrieve student data", e);
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.getWriter().write("{\"error\":\"Unable to retrieve student data\"}");
		}

	}

	/**
	 * Processes POST requests to add a new student. Reads student data from the
	 * request body in JSON format and delegates the operation to the StudentService
	 *
	 * @param request  the HTTP request containing student data
	 * @param response the HTTP response containing the operation result
	 * @throws ServletException if a servlet-related error occurs
	 * @throws IOException      if an I/O error occurs
	 */

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		logger.debug("Received POST request to add student");

		try {
			addStudent(request, response);

		} catch (IllegalArgumentException e) {

			logger.warn("Invalid student data: {}", e.getMessage());
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");

		} catch (Exception e) {
			logger.error("Failed to add student", e);
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.getWriter().write("{\"error\":\"Unable to add student\"}");
		}
	}

	/**
	 * Processes PUT requests to update an existing student Reads updated student
	 * data from the request body in JSON format and delegates the operation to the
	 * StudentService
	 */
	@Override
	protected void doPut(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		logger.debug("Received PUT request to update student");

		try {
			updateStudent(request, response);

		} catch (IllegalArgumentException e) {
			logger.warn("Invalid student data: {}", e.getMessage());
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");

		} catch (Exception e) {
			logger.error("Failed to update student", e);
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.getWriter().write("{\"error\":\"Unable to update student\"}");
		}
	}

	/**
	 * Processes DELETE requests to delete an existing student Retrieves the
	 * student's national ID from the query parameter and delegates the operation to
	 * the StudentService
	 */
	@Override
	protected void doDelete(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		logger.debug("Received DELETE request to delete student");

		try {
			deleteStudent(request, response);

		} catch (IllegalArgumentException e) {
			logger.warn("Invalid national ID: {}", e.getMessage());
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");

		} catch (Exception e) {
			logger.error("Failed to delete student", e);
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.getWriter().write("{\"error\":\"Unable to delete student\"}");
		}
	}

	/**
	 * Retrieves all students and writes them to the HTTP response in JSON
	 */
	private void getAllStudents(HttpServletRequest request, HttpServletResponse response) throws Exception {

		List<Student> students = studentService.getAllStudents();

		response.setStatus(HttpServletResponse.SC_OK);
		response.getWriter().write(gson.toJson(students));

		logger.info("Successfully retrieved all students");
	}

	/**
	 * Retrieves a specific student using the national ID and writes the student
	 * details in JSON
	 */
	private void getStudentByNationalId(HttpServletRequest request, HttpServletResponse response) throws Exception {

		String nationalId = request.getParameter("nationalId");
		logger.debug("Attempting to retrieve student: {}", nationalId);
		Student student = studentService.findStudentByNationalId(nationalId);

		if (student == null) {
			logger.warn("Student not found: {}", nationalId);
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			response.getWriter().write("{\"error\":\"Student not found\"}");

		} else {

			response.setStatus(HttpServletResponse.SC_OK);
			response.getWriter().write(gson.toJson(student));

			logger.info("Successfully retrieved student: {}", nationalId);
		}
	}

	/**
	 * Retrieves all courses registered by a student and writes them to the HTTP
	 * response in JSON format.
	 */
	private void getStudentCourses(HttpServletRequest request, HttpServletResponse response) throws Exception {

		String nationalId = request.getParameter("nationalId");
		logger.debug("Attempting to retrieve courses for student: {}", nationalId);
		List<Course> courses = studentService.getStudentCourses(nationalId);

		response.setStatus(HttpServletResponse.SC_OK);
		response.getWriter().write(gson.toJson(courses));

		logger.info("Successfully retrieved courses for student: {}", nationalId);
	}

	private void addStudent(HttpServletRequest request, HttpServletResponse response) throws Exception {

		logger.debug("Reading student data from request body");

		Student student = gson.fromJson(request.getReader(), Student.class);

		if (student == null) {

			logger.warn("Student data is missing from request body");
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().write("{\"error\":\"Student data is required\"}");
			return;
		}

		logger.info("Attempting to add student: {}", student.getNationalId());

		studentService.addStudent(student);

		response.setStatus(HttpServletResponse.SC_CREATED);
		response.getWriter().write("{\"message\":\"Student added successfully\"}");

		logger.info("Student added successfully: {}", student.getNationalId());
	}

	/**
	 * Updates an existing student using the provided student data. Reads the
	 * national ID from the query parameter and the updated student information from
	 * the JSON request body.
	 */
	private void updateStudent(HttpServletRequest request, HttpServletResponse response) throws Exception {

		String nationalId = request.getParameter("nationalId");

		logger.debug("Reading updated student data from request body");

		Student student = gson.fromJson(request.getReader(), Student.class);

		if (student == null) {
			logger.warn("Student data is missing from request body");
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.getWriter().write("{\"error\":\"Student data is required\"}");
			return;
		}

		logger.info("Attempting to update student: {}", nationalId);

		boolean updated = studentService.updateStudent(nationalId, student.getName(), student.getAge(),
				student.getGrade());

		if (!updated) {
			logger.warn("Student not found for update: {}", nationalId);
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			response.getWriter().write("{\"error\":\"Student not found\"}");
		} else {
			response.setStatus(HttpServletResponse.SC_OK);
			response.getWriter().write("{\"message\":\"Student updated successfully\"}");
			logger.info("Student updated successfully: {}", nationalId);
		}
	}

	/**
	 * Deletes an existing student using the provided national ID.
	 */
	private void deleteStudent(HttpServletRequest request, HttpServletResponse response) throws Exception {

		String nationalId = request.getParameter("nationalId");

		logger.info("Attempting to delete student: {}", nationalId);

		boolean deleted = studentService.deleteStudent(nationalId);

		if (!deleted) {
			logger.warn("Student not found for deletion: {}", nationalId);
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			response.getWriter().write("{\"error\":\"Student not found\"}");
		} else {
			response.setStatus(HttpServletResponse.SC_OK);
			response.getWriter().write("{\"message\":\"Student deleted successfully\"}");
			logger.info("Student deleted successfully: {}", nationalId);
		}
	}

}
