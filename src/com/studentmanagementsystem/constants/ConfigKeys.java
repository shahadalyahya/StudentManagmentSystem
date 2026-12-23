package com.studentmanagementsystem.constants;

/**
 * Holds the configuration file name and its property keys.
 */
public final class ConfigKeys {

	private ConfigKeys() {
	}

	public static final String CONFIG_FILE = "config.properties";

	public static final String DATABASE_URL = "database.url";

	public static final String STUDENT_FILE_PATH = "student.file.path";

	// Tomcat folder (system property), used as the base for relative file paths
	public static final String SERVER_BASE_FOLDER = "catalina.base";

	// Used when the application does not run on Tomcat
	public static final String CURRENT_FOLDER = ".";
}
