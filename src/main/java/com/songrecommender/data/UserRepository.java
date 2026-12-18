package com.songrecommender.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.songrecommender.db.DatabaseConnector;

public class UserRepository {
	private final DatabaseConnector db;
	private final PasswordHasher hasher;

	public UserRepository() {
		this.db = DatabaseConnector.getInstance();
		this.hasher = new PasswordHasher();
	}

	public boolean doesUserExist(int userId) {
		String query = "SELECT 1 FROM users WHERE user_id = ?;";
		Connection conn = db.getConnection();
		if (conn == null) {
			return false;
		}
		try (PreparedStatement pstmt = conn.prepareStatement(query)) {
			pstmt.setInt(1, userId);
			try (ResultSet rs = pstmt.executeQuery()) {
				return rs.next();
			}
		} catch (SQLException e) {
			System.err.println("[ERROR] Failed to check user existence: " + e.getMessage());
			return false;
		}
	}

	public Integer findUserIdByUsername(String username) {
		if (username == null || username.isBlank()) {
			return null;
		}
		String query = "SELECT user_id FROM users WHERE LOWER(username) = LOWER(?) LIMIT 1;";
		Connection conn = db.getConnection();
		if (conn == null) {
			return null;
		}
		try (PreparedStatement pstmt = conn.prepareStatement(query)) {
			pstmt.setString(1, username.trim());
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return rs.getInt("user_id");
				}
			}
		} catch (SQLException e) {
			System.err.println("[ERROR] Failed to find user by username: " + e.getMessage());
		}
		return null;
	}

	public boolean isUsernameTaken(String username) {
		return findUserIdByUsername(username) != null;
	}

	public boolean verifyUser(int userId, String password) {
		if (password == null) {
			return false;
		}
		String query = "SELECT password_hash FROM users WHERE user_id = ?;";
		Connection conn = db.getConnection();
		if (conn == null) {
			return false;
		}
		try (PreparedStatement pstmt = conn.prepareStatement(query)) {
			pstmt.setInt(1, userId);
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					String storedHash = rs.getString("password_hash");
					if (hasher.verify(password, storedHash)) {
						if (hasher.needsRehash(storedHash)) {
							upgradePasswordHash(conn, userId, password);
						}
						return true;
					}
				}
			}
		} catch (SQLException e) {
			System.err.println("[ERROR] Failed to verify user credentials: " + e.getMessage());
		}
		return false;
	}

	private void upgradePasswordHash(Connection conn, int userId, String rawPassword) {
		String updateQuery = "UPDATE users SET password_hash = ? WHERE user_id = ?;";
		try (PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
			pstmt.setString(1, hasher.hash(rawPassword));
			pstmt.setInt(2, userId);
			pstmt.executeUpdate();
		} catch (SQLException e) {
			System.err.println("[WARN] Could not upgrade legacy password hash: " + e.getMessage());
		}
	}

	public String getUserName(int userId) {
		String query = "SELECT username FROM users WHERE user_id = ?;";
		Connection conn = db.getConnection();
		if (conn == null) {
			return null;
		}
		try (PreparedStatement pstmt = conn.prepareStatement(query)) {
			pstmt.setInt(1, userId);
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return rs.getString("username");
				}
			}
		} catch (SQLException e) {
			System.err.println("[ERROR] Failed to fetch username: " + e.getMessage());
		}
		return null;
	}

	public boolean saveUser(int userId, String name, String password) {
		String query = "INSERT INTO users(user_id, username, password_hash) VALUES(?, ?, ?);";
		Connection conn = db.getConnection();
		if (conn == null) {
			return false;
		}
		try (PreparedStatement pstmt = conn.prepareStatement(query)) {
			pstmt.setInt(1, userId);
			pstmt.setString(2, name.trim());
			pstmt.setString(3, hasher.hash(password));
			return pstmt.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("[ERROR] Failed to save user: " + e.getMessage());
			return false;
		}
	}

	public int getNewUserId() {
		String query = "SELECT COALESCE(MAX(user_id), 0) AS max_id FROM users;";
		Connection conn = db.getConnection();
		if (conn == null) {
			return 1;
		}
		try (Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(query)) {
			if (rs.next()) {
				return rs.getInt("max_id") + 1;
			}
		} catch (SQLException e) {
			System.err.println("[ERROR] Failed to generate new user ID: " + e.getMessage());
		}
		return 1;
	}
}
