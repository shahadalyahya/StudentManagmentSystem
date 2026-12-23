package com.studentmanagementsystem.util;

import java.io.IOException;
import java.util.Collections;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.google.gson.Gson;

/**
 * Helper methods for the servlets: reading the request path and body, and
 * writing JSON responses.
 */
public final class WebUtil {

	private static final Gson gson = new Gson();

	private static final String JSON_CONTENT_TYPE = "application/json";

	private static final String ENCODING = "UTF-8";

	private WebUtil() {
	}

	/**
	 * Splits the path after the servlet mapping into parts. For example
	 * "/1234567890/courses" gives ["1234567890", "courses"], and an empty path
	 * gives an empty array.
	 */
	public static String[] getPathParts(HttpServletRequest request) {
		String path = request.getPathInfo();

		if (path == null || path.equals("/")) {
			return new String[0];
		}

		return path.substring(1).split("/");
	}

	/**
	 * Reads the JSON request body as an object of the given type, or returns null
	 * if the body is empty.
	 *
	 * @throws com.google.gson.JsonParseException if the body is not valid JSON
	 */
	public static <T> T readJson(HttpServletRequest request, Class<T> type) throws IOException {
		request.setCharacterEncoding(ENCODING);
		return gson.fromJson(request.getReader(), type);
	}

	/**
	 * Writes the object as JSON with the given status code.
	 */
	public static void writeJson(HttpServletResponse response, int status, Object body) throws IOException {
		response.setStatus(status);
		response.setContentType(JSON_CONTENT_TYPE);
		response.setCharacterEncoding(ENCODING);
		response.getWriter().write(gson.toJson(body));
	}

	/**
	 * Writes a success message as {"message": "..."}.
	 */
	public static void writeMessage(HttpServletResponse response, int status, String message) throws IOException {
		writeJson(response, status, Collections.singletonMap("message", message));
	}

	/**
	 * Writes an error message as {"error": "..."}.
	 */
	public static void writeError(HttpServletResponse response, int status, String message) throws IOException {
		writeJson(response, status, Collections.singletonMap("error", message));
	}
}
