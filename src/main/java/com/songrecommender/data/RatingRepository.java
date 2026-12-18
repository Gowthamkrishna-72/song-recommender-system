package com.songrecommender.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.songrecommender.db.DatabaseConnector;
import com.songrecommender.model.Song;

public class RatingRepository {
	private final DatabaseConnector db;

	public RatingRepository() {
		this.db = DatabaseConnector.getInstance();
	}

	public Map<Integer, Integer> loadAllRatings(int userId, List<Song> songs) {
		Map<Integer, Integer> ratings = new HashMap<>();
		String query = "SELECT song_id, rating FROM ratings WHERE user_id = ?;";
		Connection conn = db.getConnection();
		if (conn == null) {
			return ratings;
		}
		try (PreparedStatement pstmt = conn.prepareStatement(query)) {
			pstmt.setInt(1, userId);
			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					ratings.put(rs.getInt("song_id"), rs.getInt("rating"));
				}
			}
		} catch (SQLException e) {
			System.err.println("[ERROR] Failed to load ratings: " + e.getMessage());
		}
		return ratings;
	}

	public void saveRatings(int userId, Map<Integer, Integer> ratings) {
		if (ratings == null) {
			return;
		}
		Connection conn = db.getConnection();
		if (conn == null) {
			return;
		}
		String deleteQuery = "DELETE FROM ratings WHERE user_id = ?;";
		String insertQuery = "INSERT INTO ratings(user_id, song_id, rating) VALUES(?, ?, ?);";
		boolean previousAutoCommit = true;
		try {
			previousAutoCommit = conn.getAutoCommit();
			conn.setAutoCommit(false);

			try (PreparedStatement deleteStmt = conn.prepareStatement(deleteQuery)) {
				deleteStmt.setInt(1, userId);
				deleteStmt.executeUpdate();
			}

			if (!ratings.isEmpty()) {
				try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
					for (Map.Entry<Integer, Integer> entry : ratings.entrySet()) {
						Integer value = entry.getValue();
						if (value != null && value >= 1 && value <= 5) {
							insertStmt.setInt(1, userId);
							insertStmt.setInt(2, entry.getKey());
							insertStmt.setInt(3, value);
							insertStmt.addBatch();
						}
					}
					insertStmt.executeBatch();
				}
			}

			conn.commit();
		} catch (SQLException e) {
			System.err.println("[ERROR] Failed to save ratings: " + e.getMessage());
			try {
				conn.rollback();
			} catch (SQLException rollbackEx) {
				System.err.println("[ERROR] Failed to rollback ratings transaction: " + rollbackEx.getMessage());
			}
		} finally {
			try {
				conn.setAutoCommit(previousAutoCommit);
			} catch (SQLException ignored) {
			}
		}
	}
}
