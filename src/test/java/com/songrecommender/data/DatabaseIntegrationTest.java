package com.songrecommender.data;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import com.songrecommender.config.AppConfig;
import com.songrecommender.db.DatabaseConnector;
import com.songrecommender.model.Song;

class DatabaseIntegrationTest {

	@Test
	void loadsSongsReadOnlyWhenDatabaseConfigured() {
		Assumptions.assumeFalse(AppConfig.getDbUser().isEmpty(), "DB_USER not configured; skipping DB integration test");
		DatabaseConnector db = DatabaseConnector.getInstance();
		Assumptions.assumeTrue(db.testConnection(), "MySQL database not reachable; skipping DB integration test");

		SongRepository songRepo = new SongRepository();
		List<Song> songs = songRepo.loadAllSongs();
		assertFalse(songs.isEmpty(), "Expected seeded songs in database");

		Song first = songRepo.getSongById(songs.get(0).getId());
		assertNotNull(first);
		assertEquals(songs.get(0).getTitle(), first.getTitle());
	}
}
