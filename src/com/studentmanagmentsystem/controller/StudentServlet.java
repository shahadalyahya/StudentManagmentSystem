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

@WebServlet(urlPatterns = "/students")
public class StudentServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private StudentService studentService = new StudentService();
	private static final Gson gson = new Gson();
	private static final Logger logger = LogManager.getLogger(StudentServlet.class);

	@Override
	public void init() throws ServletException {
		System.out.println("StudentServlet Initialized!");
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		try {
			List<Student> students = studentService.getAllStudents();
			String json = gson.toJson(students);

			response.setStatus(HttpServletResponse.SC_OK);
			response.getWriter().write(json);

			logger.info("Successfully retrieved all students");

		} catch (Exception e) {
			logger.error("Failed to retrieve students", e);
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.getWriter().write("{\"error\":\"Unable to retrieve students\"}");
		}
	}

}
