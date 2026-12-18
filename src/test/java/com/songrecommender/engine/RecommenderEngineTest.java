package com.songrecommender.engine;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.songrecommender.model.Genre;
import com.songrecommender.model.Mood;
import com.songrecommender.model.Song;

class RecommenderEngineTest {

	private final RecommenderEngine engine = new RecommenderEngine();

	private List<Song> sampleSongs() {
		return Arrays.asList(
				new Song(1, "Happy Dance", "Artist A", Genre.POP, 0.90, 0.90, 0.90, 128.0, 450, 100, "https://youtube.com/1"),
				new Song(2, "Sad Ballad", "Artist B", Genre.ROMANCE, 0.20, 0.25, 0.15, 70.0, 480, 100, "https://youtube.com/2"),
				new Song(3, "Rock Anthem", "Artist C", Genre.ROCK, 0.95, 0.50, 0.40, 145.0, 420, 100, "https://youtube.com/3"),
				new Song(4, "Pop Hit", "Artist D", Genre.POP, 0.75, 0.80, 0.70, 120.0, 490, 100, "https://youtube.com/4")
		);
	}

	@Test
	void recommendByMoodReturnsBestMatchingSongFirst() {
		List<Song> songs = sampleSongs();
		Mood happyMood = new Mood(0.90, 0.90, 0.90, 128.0);

		List<Song> recs = engine.recommendByMood(songs, Collections.emptyMap(), happyMood, null, 2);

		assertEquals(2, recs.size());
		assertEquals("Happy Dance", recs.get(0).getTitle());
	}

	@Test
	void recommendByMoodExcludesAlreadyRatedSongsWhenUnratedExist() {
		List<Song> songs = sampleSongs();
		Mood happyMood = new Mood(0.90, 0.90, 0.90, 128.0);
		Map<Integer, Integer> ratings = new HashMap<>();
		ratings.put(1, 5); // Already rated "Happy Dance"

		List<Song> recs = engine.recommendByMood(songs, ratings, happyMood, null, 3);

		assertFalse(recs.stream().anyMatch(s -> s.getId() == 1));
		assertEquals(3, recs.size());
	}

	@Test
	void recommendPopularFiltersByGenreAndSortsDescending() {
		List<Song> songs = sampleSongs();

		List<Song> popTop = engine.recommendPopular(songs, Genre.POP, 5);

		assertEquals(2, popTop.size());
		assertEquals("Pop Hit", popTop.get(0).getTitle());
		assertEquals("Happy Dance", popTop.get(1).getTitle());
	}

	@Test
	void recommendGeneralFallsBackToPopularWhenUserHasNoHistory() {
		List<Song> songs = sampleSongs();

		List<Song> recs = engine.recommendGeneral(songs, Collections.emptyMap(), null, 2);

		assertEquals(2, recs.size());
		assertEquals("Pop Hit", recs.get(0).getTitle());
		assertEquals("Sad Ballad", recs.get(1).getTitle());
	}

	@Test
	void handlesNullAndEmptyInputsGracefully() {
		assertTrue(engine.recommendByMood(null, null, new Mood(), null, 5).isEmpty());
		assertTrue(engine.recommendByMood(sampleSongs(), null, null, null, 5).isEmpty());
		assertTrue(engine.recommendGeneral(Collections.emptyList(), null, null, 5).isEmpty());
		assertTrue(engine.recommendPopular(sampleSongs(), null, 5).isEmpty());
		assertTrue(engine.recommendPopular(sampleSongs(), Genre.ROCK, 0).isEmpty());
	}
}
