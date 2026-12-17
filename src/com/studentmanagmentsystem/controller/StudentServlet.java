package com.studentmanagmentsystem.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.gson.Gson;
import com.studentmanagmentsystem.model.Student;
import com.studentmanagmentsystem.service.StudentService;

@WebServlet(urlPatterns = "/students/*")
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

		try {

			if (path == null || path.equals("/")) {
				getAllStudents(request, response);

			} else {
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
	 * Retrieves all students and writes them to the HTTP response in JSON
	 */
	private void getAllStudents(HttpServletRequest request, HttpServletResponse response) throws Exception {

		List<Student> students = studentService.getAllStudents();

		response.setStatus(HttpServletResponse.SC_OK);
		response.getWriter().write(gson.toJson(students));

		logger.info("Successfully retrieved all students");
	}

}
