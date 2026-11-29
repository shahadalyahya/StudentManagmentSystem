package com.studentmanagmentsystem.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.studentmanagmentsystem.util.ConfigLoader;

public class DatabaseService {

	private static String DB_URL = ConfigLoader.getProperty("database.url");

	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(DB_URL);
	}

	public void addStudent() throws SQLException {

		String sql = "INSERT INTO Students VALUES (?, ?, ?, ?)";

		try (Connection conn = DatabaseService.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, "1234567890");
			stmt.setString(2, "Ahmed");
			stmt.setInt(3, 22);
			stmt.setDouble(4, 95.5);

			stmt.executeUpdate();
		}
	}

	public void deleteStudent(String nationalId) throws SQLException {

		String sql = "DELETE FROM Students WHERE nationalId = ?";

		try (Connection conn = DatabaseService.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, nationalId);

			int affectedRows = stmt.executeUpdate();

			if (affectedRows == 0) {
				throw new IllegalArgumentException("Student not found");
			}
		}
	}

	public void showStudents() throws SQLException {

		String sql = "SELECT * FROM Students";

		try (Connection conn = DatabaseService.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql);
				ResultSet rs = stmt.executeQuery()) {

			if (!rs.next()) {
				System.out.println("No students found.");
				return;
			}

			do {
				System.out.println("National ID: " + rs.getString("nationalId"));
				System.out.println("Name: " + rs.getString("studentName"));
				System.out.println("Age: " + rs.getInt("age"));
				System.out.println("Grade: " + rs.getDouble("grade"));
				System.out.println("--------------------");

			} while (rs.next());
		}
	}

}
