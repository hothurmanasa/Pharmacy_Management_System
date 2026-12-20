package com.demo.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

	// change these three values to match your MySQL setup
	private static final String url = "jdbc:mysql://localhost:3307/pharmacy_db";
	private static final String user = "root";
	private static final String pwd = "Manasa@2004";

	static {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			throw new ExceptionInInitializerError(e);
		}
	}

	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(url, user, pwd);
	}
}
