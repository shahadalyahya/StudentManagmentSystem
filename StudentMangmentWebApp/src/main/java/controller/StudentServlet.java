package controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import service.StudentService;

@WebServlet(urlPatterns = "/students")
public class StudentServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private StudentService studentService = new StudentService();

	@Override
	public void init() throws ServletException {
		System.out.println("StudentServlet Initialized!");
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setContentType("text/html");
		response.setCharacterEncoding("UTF-8");

		response.getWriter().println("<h1>Student Management System</h1>");
		response.getWriter().println("<p>Welcome to our Web Application!</p>");
	}


}
