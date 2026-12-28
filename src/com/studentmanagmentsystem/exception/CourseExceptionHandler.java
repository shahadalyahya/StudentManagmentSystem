package com.studentmanagmentsystem.exception;

import java.io.IOException;
import java.util.Collections;

import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

public class CourseExceptionHandler {
	
	 	private static final Logger logger = LogManager.getLogger(CourseExceptionHandler.class);
	    private static final Gson gson = new Gson();

	    private CourseExceptionHandler() {
	    }



	    public static class CourseNotFoundException extends RuntimeException {
	        public CourseNotFoundException(String message) {
	            super(message);
	        }
	    }

	    public static class DuplicateCourseException extends RuntimeException {
	        public DuplicateCourseException(String message) {
	            super(message);
	        }
	    }

	    public static class ValidationException extends RuntimeException {
	        public ValidationException(String message) {
	            super(message);
	        }
	    }


	    public static void handleException(Exception e, HttpServletResponse res) throws IOException {
	        int status;
	        String message;

	        if (e instanceof CourseNotFoundException) {
	            status = HttpServletResponse.SC_NOT_FOUND;
	            message = e.getMessage();

	        } else if (e instanceof DuplicateCourseException) {
	            status = HttpServletResponse.SC_CONFLICT;
	            message = e.getMessage();

	        } else if (e instanceof ValidationException) {
	            status = HttpServletResponse.SC_BAD_REQUEST;
	            message = e.getMessage();

	        } else if (e instanceof JsonSyntaxException) {
	            status = HttpServletResponse.SC_BAD_REQUEST;
	            message = "Invalid JSON format";

	        } else {
	            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
	            message = "Internal server error";

	            logger.error("Unexpected server error", e);
	        }

	        if (res.isCommitted()) {
	            throw new IOException("Response already committed", e);
	        }

	        res.resetBuffer();
	        res.setContentType("application/json;charset=UTF-8");
	        res.setStatus(status);

	        gson.toJson(
	            Collections.singletonMap("message", message),
	            res.getWriter()
	        );
	    }
}
