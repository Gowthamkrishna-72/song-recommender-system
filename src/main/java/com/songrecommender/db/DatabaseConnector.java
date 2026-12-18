package com.songrecommender.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.songrecommender.config.AppConfig;

/**
 * Thread-safe singleton manager for JDBC MySQL connections.
 * Reads connection details from environment variables / .env via {@link AppConfig}.
 */
public class DatabaseConnector {
	private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

	private static volatile DatabaseConnector instance;
	private Connection conn;

	private DatabaseConnector() {
		try {
			Class.forName(DRIVER);
		} catch (ClassNotFoundException e) {
			System.err.println("[ERROR] MySQL JDBC Driver not found: " + e.getMessage());
		}
	}

	public static DatabaseConnector getInstance() {
		if (instance == null) {
			synchronized (DatabaseConnector.class) {
				if (instance == null) {
					instance = new DatabaseConnector();
				}
			}
		}
		return instance;
	}

	public synchronized Connection getConnection() {
		try {
			if (conn == null || conn.isClosed() || !conn.isValid(2)) {
				String url = AppConfig.getDbUrl();
				String user = AppConfig.getDbUser();
				String password = AppConfig.getDbPassword();
				if (user.isEmpty()) {
					throw new SQLException("Database credentials not configured. Set DB_USER and DB_PASSWORD in .env or environment variables.");
				}
				conn = DriverManager.getConnection(url, user, password);
			}
		} catch (SQLException e) {
			System.err.println("[ERROR] Database connection failed: " + e.getMessage());
			conn = null;
		}
		return conn;
	}

	public synchronized boolean testConnection() {
		Connection active = getConnection();
		if (active == null) {
			return false;
		}
		try {
			return !active.isClosed() && active.isValid(2);
		} catch (SQLException e) {
			return false;
		}
	}

	public synchronized void closeConnection() {
		try {
			if (conn != null && !conn.isClosed()) {
				conn.close();
			}
		} catch (SQLException e) {
			System.err.println("[WARN] Failed to close database connection: " + e.getMessage());
		} finally {
			conn = null;
		}
	}

	public void closeStatement(Statement stmt) {
		try {
			if (stmt != null) {
				stmt.close();
			}
		} catch (SQLException e) {
			System.err.println("[WARN] Failed to close statement: " + e.getMessage());
		}
	}

	public void closePreparedStatement(PreparedStatement pstmt) {
		try {
			if (pstmt != null) {
				pstmt.close();
			}
		} catch (SQLException e) {
			System.err.println("[WARN] Failed to close prepared statement: " + e.getMessage());
		}
	}

	public void closeResultSet(ResultSet rs) {
		try {
			if (rs != null) {
				rs.close();
			}
		} catch (SQLException e) {
			System.err.println("[WARN] Failed to close result set: " + e.getMessage());
		}
	}
}
