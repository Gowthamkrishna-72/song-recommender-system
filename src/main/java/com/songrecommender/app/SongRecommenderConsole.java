package com.songrecommender.app;

import java.util.*;
import com.songrecommender.api.GeminiMoodDetector;
import com.songrecommender.api.MoodDetector;
import com.songrecommender.data.*;
import com.songrecommender.db.DatabaseConnector;
import com.songrecommender.engine.RecommenderEngine;
import com.songrecommender.model.*;

public class SongRecommenderConsole {
	private final SongRepository songRepository = new SongRepository();
	private final UserRepository userRepository = new UserRepository();
	private final RatingRepository ratingRepository = new RatingRepository();
	private final MoodHistoryRepository moodRepository = new MoodHistoryRepository();
	private final MoodDetector detector = new GeminiMoodDetector();
	private final RecommenderEngine engine = new RecommenderEngine();
	private final Scanner input = new Scanner(System.in);
	private List<Song> allSongs;
	private Map<Integer, Integer> userRatings;
	private int currentUserId;

	public static void main(String[] args) {
		new SongRecommenderConsole().start();
	}

	public void start() {
		if (!DatabaseConnector.getInstance().testConnection()) {
			System.err.println("[ERROR] Cannot connect to MySQL database. Check .env / environment variables (DB_USER, DB_PASSWORD, DB_URL).");
			return;
		}

		allSongs = songRepository.loadAllSongs();

		System.out.println("=== Song Recommender System ===");
		System.out.println("(1) Log In");
		System.out.println("(2) Register");
		int choice = readIntInRange("Choose option (1 or 2): ", 1, 2);

		String userName;
		if (choice == 1) {
			System.out.print("Enter User ID or Username: ");
			String identifier = input.nextLine().trim();
			Integer resolvedId = resolveUserId(identifier);
			if (resolvedId == null || !userRepository.doesUserExist(resolvedId)) {
				System.out.println("Invalid credentials or user not found.");
				return;
			}
			currentUserId = resolvedId;
			System.out.print("Enter Password: ");
			String password = input.nextLine();
			if (!userRepository.verifyUser(currentUserId, password)) {
				System.out.println("Invalid credentials or user not found.");
				return;
			}
			userName = userRepository.getUserName(currentUserId);
		} else {
			System.out.print("Enter Username: ");
			userName = input.nextLine().trim();
			if (userName.isEmpty()) {
				System.out.println("Username cannot be empty.");
				return;
			}
			if (userRepository.isUsernameTaken(userName)) {
				System.out.println("That username is already taken.");
				return;
			}
			System.out.print("Set Password (min 6 characters): ");
			String password = input.nextLine();
			if (password.length() < 6) {
				System.out.println("Password must contain at least 6 characters.");
				return;
			}
			currentUserId = userRepository.getNewUserId();
			if (!userRepository.saveUser(currentUserId, userName, password)) {
				System.out.println("Registration failed. Please try again.");
				return;
			}
			System.out.println("Account created! Your User ID is: " + currentUserId);
		}

		System.out.println("\nWelcome, " + userName + "!");

		userRatings = ratingRepository.loadAllRatings(currentUserId, allSongs);
		Mood averageMood = moodRepository.loadAverageMood(currentUserId);

		List<Song> generalRecommendedSongs = engine.recommendGeneral(allSongs, userRatings, averageMood, 5);
		System.out.println("\n=== Recommended For You ===");
		for (Song song : generalRecommendedSongs) {
			System.out.println("Title: " + song.getTitle() + " | Artist: " + song.getArtist());
		}

		for (Genre genre : Genre.values()) {
			System.out.println("\n=== Popular " + genre + " Songs ===");
			List<Song> popularRecommendedSongs = engine.recommendPopular(allSongs, genre, 5);
			for (Song song : popularRecommendedSongs) {
				System.out.println("Title: " + song.getTitle() + " | Artist: " + song.getArtist()
						+ " | Average Rating: " + String.format("%.1f", song.getAverageRating()));
			}
		}

		char another;
		do {
			System.out.print("\nHow are you feeling today? ");
			String userInput = input.nextLine().trim();
			Mood currentMood = detector.detect(userInput);

			if (currentMood != null) {
				moodRepository.saveMood(currentUserId, currentMood, System.currentTimeMillis());
				averageMood = moodRepository.loadAverageMood(currentUserId);

				List<Song> moodRecommendations = engine.recommendByMood(allSongs, userRatings, currentMood, averageMood, 3);
				System.out.println("\nBased on your mood, try these songs:");
				for (Song song : moodRecommendations) {
					System.out.println("Title: " + song.getTitle() + " | Artist: " + song.getArtist());
				}

				if (!moodRecommendations.isEmpty()) {
					System.out.print("\nWould you like to rate these songs? (Y/N): ");
					if (input.nextLine().trim().equalsIgnoreCase("Y")) {
						for (Song song : moodRecommendations) {
							int rating = readIntInRange("Rate \"" + song.getTitle() + "\" (1-5, or 0 to skip): ", 0, 5);
							if (rating >= 1 && rating <= 5) {
								int oldRating = userRatings.getOrDefault(song.getId(), 0);
								userRatings.put(song.getId(), rating);
								double newTotal = song.getTotalRating() + (oldRating == 0 ? rating : (rating - oldRating));
								int newCount = song.getRatingCount() + (oldRating == 0 ? 1 : 0);
								song.setAverageRating(newTotal, newCount);
								songRepository.updateSongAverageRating(song.getId(), newTotal, newCount);
							}
						}
						ratingRepository.saveRatings(currentUserId, userRatings);
						System.out.println("Ratings were saved!");
					}
				}
			} else {
				System.out.println("Mood was not recognized.");
			}

			System.out.print("\nContinue chatting? (Y/N): ");
			String continueChat = input.nextLine().trim();
			another = continueChat.isEmpty() ? 'N' : continueChat.toUpperCase(Locale.ROOT).charAt(0);
		} while (another == 'Y');

		DatabaseConnector.getInstance().closeConnection();
		input.close();
	}

	private Integer resolveUserId(String identifier) {
		if (identifier == null || identifier.isEmpty()) {
			return null;
		}
		try {
			return Integer.parseInt(identifier);
		} catch (NumberFormatException e) {
			return userRepository.findUserIdByUsername(identifier);
		}
	}

	private int readIntInRange(String prompt, int min, int max) {
		while (true) {
			System.out.print(prompt);
			String raw = input.nextLine().trim();
			try {
				int val = Integer.parseInt(raw);
				if (val >= min && val <= max) {
					return val;
				}
			} catch (NumberFormatException ignored) {
			}
			System.out.println("Please enter a number between " + min + " and " + max + ".");
		}
	}
}
