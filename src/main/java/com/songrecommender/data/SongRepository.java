package com.songrecommender.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.songrecommender.db.DatabaseConnector;
import com.songrecommender.model.Genre;
import com.songrecommender.model.Song;

public class SongRepository {
	private final DatabaseConnector db;

	public SongRepository() {
		this.db = DatabaseConnector.getInstance();
	}

	public List<Song> loadAllSongs() {
		List<Song> songs = new ArrayList<>();
		String query = "SELECT song_id, title, artist, genre, energy, danceability, positivity, tempo, total_rating, rating_count, youtube_url FROM songs ORDER BY song_id;";
		Connection conn = db.getConnection();
		if (conn == null) {
			return songs;
		}
		try (Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(query)) {
			while (rs.next()) {
				songs.add(mapRow(rs));
			}
		} catch (SQLException e) {
			System.err.println("[ERROR] Failed to load songs: " + e.getMessage());
		}
		return songs;
	}

	public Map<Integer, Song> getAllSongs() {
		Map<Integer, Song> songData = new HashMap<>();
		for (Song song : loadAllSongs()) {
			songData.put(song.getId(), song);
		}
		return songData;
	}

	public Song getSongById(int songId) {
		String query = "SELECT song_id, title, artist, genre, energy, danceability, positivity, tempo, total_rating, rating_count, youtube_url FROM songs WHERE song_id = ?;";
		Connection conn = db.getConnection();
		if (conn == null) {
			return null;
		}
		try (PreparedStatement pstmt = conn.prepareStatement(query)) {
			pstmt.setInt(1, songId);
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return mapRow(rs);
				}
			}
		} catch (SQLException e) {
			System.err.println("[ERROR] Failed to load song by ID: " + e.getMessage());
		}
		return null;
	}

	public void updateSongAverageRating(int songId, double totalRating, int ratingCount) {
		String query = "UPDATE songs SET total_rating = ?, rating_count = ? WHERE song_id = ?;";
		Connection conn = db.getConnection();
		if (conn == null) {
			return;
		}
		try (PreparedStatement pstmt = conn.prepareStatement(query)) {
			pstmt.setDouble(1, totalRating);
			pstmt.setInt(2, ratingCount);
			pstmt.setInt(3, songId);
			pstmt.executeUpdate();
		} catch (SQLException e) {
			System.err.println("[ERROR] Failed to update song rating: " + e.getMessage());
		}
	}

	public void updateYoutubeUrl(int songId, String youtubeUrl) {
		String query = "UPDATE songs SET youtube_url = ? WHERE song_id = ?;";
		Connection conn = db.getConnection();
		if (conn == null) {
			return;
		}
		try (PreparedStatement pstmt = conn.prepareStatement(query)) {
			pstmt.setString(1, youtubeUrl);
			pstmt.setInt(2, songId);
			pstmt.executeUpdate();
		} catch (SQLException e) {
			System.err.println("[ERROR] Failed to update YouTube URL: " + e.getMessage());
		}
	}

	private Song mapRow(ResultSet rs) throws SQLException {
		Genre genre = parseGenre(rs.getString("genre"));
		return new Song(
				rs.getInt("song_id"),
				rs.getString("title"),
				rs.getString("artist"),
				genre,
				rs.getDouble("energy"),
				rs.getDouble("danceability"),
				rs.getDouble("positivity"),
				rs.getDouble("tempo"),
				rs.getDouble("total_rating"),
				rs.getInt("rating_count"),
				rs.getString("youtube_url"));
	}

	private Genre parseGenre(String rawGenre) {
		if (rawGenre == null || rawGenre.isBlank()) {
			return Genre.POP;
		}
		try {
			return Genre.valueOf(rawGenre.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return Genre.POP;
		}
	}
}
