
package com.studentmanagementsystem.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

	private static final String URL = ConfigLoader.getProperty("database.url");

	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(URL);
	}
}
