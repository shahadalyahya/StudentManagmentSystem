
package com.studentmanagmentsystem.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

	private static final String URL = ConfigLoader.getProperty("database.url");

	public static Connection getConnection() throws SQLException {
		
		 try {
		        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
		    } catch (ClassNotFoundException e) {
		        throw new SQLException("SQL Server JDBC Driver not found", e);
		    }

		return DriverManager.getConnection(URL);
	}
}
