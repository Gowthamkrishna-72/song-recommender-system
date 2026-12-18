package com.songrecommender.engine;

import java.util.*;
import com.songrecommender.model.*;

/**
 * Content-based and mood-aware song recommendation engine using cosine similarity.
 */
public class RecommenderEngine {

	private double cosine(double[] vector1, double[] vector2) {
		if (vector1 == null || vector2 == null || vector1.length == 0 || vector2.length == 0) {
			return 0;
		}
		double dot = 0, magnitude1 = 0, magnitude2 = 0;
		int minimumVectorLength = Math.min(vector1.length, vector2.length);
		for (int i = 0; i < minimumVectorLength; i++) {
			dot += vector1[i] * vector2[i];
			magnitude1 += vector1[i] * vector1[i];
			magnitude2 += vector2[i] * vector2[i];
		}
		if (magnitude1 == 0 || magnitude2 == 0) {
			return 0;
		}
		return dot / (Math.sqrt(magnitude1) * Math.sqrt(magnitude2));
	}

	private double[] buildPreferenceVector(List<Song> songs, Map<Integer, Integer> ratings) {
		if (songs == null || songs.isEmpty()) {
			return new double[8];
		}
		int vectorSize = songs.get(0).toVector().length;
		if (ratings == null || ratings.isEmpty()) {
			return new double[vectorSize];
		}

		Map<Integer, Song> songById = new HashMap<>(songs.size() * 2);
		for (Song song : songs) {
			songById.put(song.getId(), song);
		}

		double[] preferenceVector = new double[vectorSize];
		double totalWeight = 0;

		for (Map.Entry<Integer, Integer> entry : ratings.entrySet()) {
			Integer ratingObj = entry.getValue();
			if (ratingObj == null || ratingObj <= 0) {
				continue;
			}
			Song song = songById.get(entry.getKey());
			if (song != null) {
				double weight = ratingObj / 5.0;
				double[] songVector = song.toVector();
				for (int i = 0; i < vectorSize; i++) {
					preferenceVector[i] += songVector[i] * weight;
				}
				totalWeight += weight;
			}
		}

		if (totalWeight > 0) {
			for (int i = 0; i < vectorSize; i++) {
				preferenceVector[i] /= totalWeight;
			}
		}

		return preferenceVector;
	}

	public List<Song> recommendByMood(List<Song> songs, Map<Integer, Integer> ratings, Mood currentMood,
			Mood averageMood, int limit) {
		if (songs == null || songs.isEmpty() || currentMood == null || limit <= 0) {
			return new ArrayList<>();
		}
		Map<Song, Double> scores = new HashMap<>();
		double[] preferenceVector = buildPreferenceVector(songs, ratings);
		double[] averageMoodVector = (averageMood != null) ? averageMood.toVector() : null;
		double[] currentMoodVector = currentMood.toVector();

		boolean unratedOnly = ratings != null && !ratings.isEmpty() && (ratings.size() < songs.size());

		for (Song song : songs) {
			if (unratedOnly && ratings.getOrDefault(song.getId(), 0) > 0) {
				continue;
			}
			double[] songVector = song.toVector();
			double preferenceScore = cosine(preferenceVector, songVector);
			double averageMoodScore = (averageMoodVector != null) ? cosine(averageMoodVector, songVector) : 0;
			double currentMoodScore = cosine(currentMoodVector, songVector);

			double hybridScore = (0.4 * preferenceScore) + (0.2 * averageMoodScore) + (0.4 * currentMoodScore);
			scores.put(song, hybridScore);
		}

		return sortAndSlice(scores, limit);
	}

	public List<Song> recommendGeneral(List<Song> songs, Map<Integer, Integer> ratings, Mood averageMood, int limit) {
		if (songs == null || songs.isEmpty() || limit <= 0) {
			return new ArrayList<>();
		}
		boolean hasRatings = ratings != null && ratings.values().stream().anyMatch(r -> r != null && r > 0);
		if (!hasRatings && averageMood == null) {
			List<Song> fallback = new ArrayList<>(songs);
			fallback.sort(new PopularSongComparator());
			return new ArrayList<>(fallback.subList(0, Math.min(limit, fallback.size())));
		}

		Map<Song, Double> scores = new HashMap<>();
		double[] preferenceVector = buildPreferenceVector(songs, ratings);
		double[] averageMoodVector = (averageMood != null) ? averageMood.toVector() : null;

		for (Song song : songs) {
			double[] songVector = song.toVector();
			double preferenceScore = cosine(preferenceVector, songVector);
			double averageMoodScore = (averageMoodVector != null) ? cosine(averageMoodVector, songVector) : 0;
			scores.put(song, (0.7 * preferenceScore) + (0.3 * averageMoodScore));
		}

		return sortAndSlice(scores, limit);
	}

	public List<Song> recommendPopular(List<Song> songs, Genre genre, int limit) {
		if (songs == null || songs.isEmpty() || genre == null || limit <= 0) {
			return new ArrayList<>();
		}
		List<Song> popularSongs = new ArrayList<>();
		for (Song song : songs) {
			if (song.getGenre() == genre) {
				popularSongs.add(song);
			}
		}

		popularSongs.sort(new PopularSongComparator());
		int size = Math.min(limit, popularSongs.size());
		return new ArrayList<>(popularSongs.subList(0, size));
	}

	private List<Song> sortAndSlice(Map<Song, Double> scores, int limit) {
		if (scores == null || scores.isEmpty() || limit <= 0) {
			return new ArrayList<>();
		}
		List<Map.Entry<Song, Double>> songScores = new ArrayList<>(scores.entrySet());
		songScores.sort(new SongScoresComparator());
		List<Song> result = new ArrayList<>();
		int count = 0;
		for (Map.Entry<Song, Double> entry : songScores) {
			if (entry.getValue() >= 0 && count < limit) {
				result.add(entry.getKey());
				count++;
			}
		}
		return result;
	}
}
