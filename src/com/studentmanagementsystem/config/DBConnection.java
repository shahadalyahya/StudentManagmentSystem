package com.studentmanagementsystem.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.studentmanagementsystem.constants.ConfigKeys;

/**
 * Opens connections to the database using the URL from the config file.
 */
public final class DBConnection {

	private static final String URL = ConfigLoader.getProperty(ConfigKeys.DATABASE_URL);

	private DBConnection() {
	}

	/**
	 * Opens a new connection. The caller must close it (try-with-resources).
	 */
	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(URL);
	}
}
