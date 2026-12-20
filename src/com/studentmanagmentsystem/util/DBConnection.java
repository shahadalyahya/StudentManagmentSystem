
package com.studentmanagmentsystem.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

	private static final String URL = ConfigLoader.getProperty("database.url");
	
	static {
	    try {
	        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
	    } catch (ClassNotFoundException e) {
	        throw new IllegalStateException("JDBC Driver not found", e);
	    }
	}
	
	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(URL);
	}
}
