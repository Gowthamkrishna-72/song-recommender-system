package com.songrecommender.api;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.songrecommender.model.Mood;

class GeminiMoodDetectorTest {

	@Test
	void heuristicDetectsHappyAndSadMoodsDistinctly() {
		Mood happy = GeminiMoodDetector.detectHeuristic("I am feeling super happy and excited to dance!");
		Mood sad = GeminiMoodDetector.detectHeuristic("Feeling really sad and lonely tonight");

		assertTrue(happy.getPositivity() > sad.getPositivity());
		assertTrue(happy.getEnergy() > sad.getEnergy());
		assertTrue(happy.getTempo() > sad.getTempo());
	}

	@Test
	void detectReturnsNullForBlankInput() {
		GeminiMoodDetector detector = new GeminiMoodDetector();
		assertNull(detector.detect("   "));
		assertNull(detector.detect(null));
	}

	@Test
	void moodVectorNormalizesTempoConsistentlyWithSongVector() {
		Mood mood = new Mood(0.5, 0.5, 0.5, 200.0);
		double[] vec = mood.toVector();
		assertEquals(4, vec.length);
		assertEquals(1.0, vec[3], 1e-6);
	}
}
