package com.songrecommender.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.songrecommender.db.DatabaseConnector;
import com.songrecommender.model.Mood;

public class MoodHistoryRepository {
	private final DatabaseConnector db;

	public MoodHistoryRepository() {
		this.db = DatabaseConnector.getInstance();
	}

	public void saveMood(int userId, Mood mood, long timestamp) {
		if (mood == null) {
			return;
		}
		String query = "INSERT INTO mood_history(user_id, energy, danceability, positivity, tempo, timestamp) VALUES(?, ?, ?, ?, ?, ?);";
		Connection conn = db.getConnection();
		if (conn == null) {
			return;
		}
		try (PreparedStatement pstmt = conn.prepareStatement(query)) {
			pstmt.setInt(1, userId);
			pstmt.setDouble(2, mood.getEnergy());
			pstmt.setDouble(3, mood.getDanceability());
			pstmt.setDouble(4, mood.getPositivity());
			pstmt.setInt(5, (int) Math.round(mood.getTempo()));
			pstmt.setLong(6, timestamp);
			pstmt.executeUpdate();
		} catch (SQLException e) {
			System.err.println("[ERROR] Failed to save mood history: " + e.getMessage());
		}
	}

	public Mood loadAverageMood(int userId) {
		double totalEnergy = 0, totalDanceability = 0, totalPositivity = 0, totalTempo = 0, totalWeight = 0;
		long currentTime = System.currentTimeMillis();

		String query = "SELECT energy, danceability, positivity, tempo, timestamp FROM mood_history WHERE user_id = ?;";
		Connection conn = db.getConnection();
		if (conn == null) {
			return null;
		}
		try (PreparedStatement pstmt = conn.prepareStatement(query)) {
			pstmt.setInt(1, userId);
			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					double energy = rs.getDouble("energy");
					double danceability = rs.getDouble("danceability");
					double positivity = rs.getDouble("positivity");
					double tempo = rs.getDouble("tempo");
					long timestamp = rs.getLong("timestamp");

					double minutesDifference = Math.abs(timestamp - currentTime) / 60000.0;
					double weight = 1.0 / (1.0 + minutesDifference);
					totalEnergy += energy * weight;
					totalDanceability += danceability * weight;
					totalPositivity += positivity * weight;
					totalTempo += tempo * weight;
					totalWeight += weight;
				}
			}
		} catch (SQLException e) {
			System.err.println("[ERROR] Failed to load average mood: " + e.getMessage());
			return null;
		}

		if (totalWeight == 0) {
			return null;
		}

		Mood averageMood = new Mood();
		averageMood.setEnergy(totalEnergy / totalWeight);
		averageMood.setDanceability(totalDanceability / totalWeight);
		averageMood.setPositivity(totalPositivity / totalWeight);
		averageMood.setTempo(totalTempo / totalWeight);
		return averageMood;
	}
}
