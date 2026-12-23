package com.studentmanagementsystem.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.studentmanagementsystem.constants.ConfigKeys;
import com.studentmanagementsystem.constants.Messages.ErrorMessage;

/**
 * Opens connections to the database using the URL from the config file.
 */
public final class DBConnection {

	private static final Logger logger = LogManager.getLogger(DBConnection.class);

	private static final String DRIVER_CLASS = "com.microsoft.sqlserver.jdbc.SQLServerDriver";

	private static final String URL = ConfigLoader.getProperty(ConfigKeys.DATABASE_URL);

	// Tomcat does not register the drivers inside the application libraries
	// automatically, so the driver is loaded here once
	static {
		try {
			Class.forName(DRIVER_CLASS);
		} catch (ClassNotFoundException e) {
			logger.error("Database driver not found: {}", DRIVER_CLASS, e);
			throw new IllegalStateException(ErrorMessage.DATABASE_DRIVER_ERROR, e);
		}
	}

	private DBConnection() {
	}

	/**
	 * Opens a new connection. The caller must close it (try-with-resources).
	 */
	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(URL);
	}
}
