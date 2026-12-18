package com.songrecommender.app;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import com.songrecommender.api.GeminiMoodDetector;
import com.songrecommender.api.MoodDetector;
import com.songrecommender.data.*;
import com.songrecommender.db.DatabaseConnector;
import com.songrecommender.engine.RecommenderEngine;
import com.songrecommender.model.*;

import java.net.URI;
import java.util.*;

public class SongRecommenderGUI extends Application {
	private Stage primaryStage;
	private Scene logInScene;
	private Scene mainScene;

	private final SongRepository songRepository = new SongRepository();
	private final UserRepository userRepository = new UserRepository();
	private final RatingRepository ratingRepository = new RatingRepository();
	private final MoodHistoryRepository moodRepository = new MoodHistoryRepository();
	private final MoodDetector moodDetector = new GeminiMoodDetector();
	private final RecommenderEngine engine = new RecommenderEngine();

	private List<Song> allSongs = new ArrayList<>();
	private Map<Integer, Integer> userRatings = new HashMap<>();
	private int currentUserId;
	private String currentUserName;
	private Mood averageMood;

	// ── Colour palette ──────────────────────────────────────────────────────────
	private static final String MIDNIGHT_BLUE = "#1B2A4A";
	private static final String CHARCOAL      = "#2E2E3A";
	private static final String SKY_BLUE      = "#5B9BD5";
	private static final String LIGHT_SKY     = "#A8C8E8";
	private static final String ROSE_PINK     = "#E8567A";
	private static final String SOFT_PINK     = "#F4A7B9";
	private static final String CREAM         = "#FFF8F0";
	private static final String WHITE         = "#FFFFFF";
	private static final String CARD_BG       = "#F9F3EE";
	private static final String DARK_TEXT     = "#1B2A4A";
	private static final String MUTED_TEXT    = "#6B7A99";

	// ── Font strings ─────────────────────────────────────────────────────────
	private static final String FONT_TITLE  = "'Gabriola'";
	private static final String FONT_BODY   = "'Palatino Linotype', 'Book Antiqua', Palatino";
	private static final String FONT_ACCENT = "'Segoe Script', 'Brush Script MT', cursive";

	// Login scene controls
	private TextField loginIdentifierField;
	private PasswordField loginPasswordField;
	private Label loginErrorLabel;
	private TextField registerUsernameField;
	private PasswordField registerPasswordField;
	private Label registerErrorLabel;

	// Main scene components
	private Label welcomeLabel;
	private Label moodStatusLabel;
	private VBox leftPanel;
	private TabPane rightTabPane;
	private TextArea chatArea;
	private TextField userInputField;
	private Button detectButton;
	private TextField searchField;
	private ComboBox<String> genreFilterCombo;
	private VBox profileRecommendedSongsContainer;
	private VBox popularSongsContainer;
	private VBox moodRecommendedSongsContainer;

	@Override
	public void start(Stage primaryStage) {
		this.primaryStage = primaryStage;
		primaryStage.setTitle("♪ Song Recommender");
		primaryStage.setWidth(1300);
		primaryStage.setHeight(800);
		primaryStage.setMinWidth(900);
		primaryStage.setMinHeight(620);

		if (DatabaseConnector.getInstance().testConnection()) {
			allSongs = songRepository.loadAllSongs();
		} else {
			showAlert(Alert.AlertType.WARNING, "Database Connection Unavailable",
					"Could not connect to MySQL.\nPlease check your .env file or DB_USER / DB_PASSWORD environment variables.");
		}

		createLogInScene();
		createMainScene();

		primaryStage.setScene(logInScene);
		primaryStage.show();
	}

	@Override
	public void stop() {
		DatabaseConnector.getInstance().closeConnection();
	}

	// ─────────────────────────────────────────────────────────────────────────
	// LOGIN SCENE
	// ─────────────────────────────────────────────────────────────────────────
	private void createLogInScene() {
		VBox logInPanel = new VBox(24);
		logInPanel.setAlignment(Pos.CENTER);
		logInPanel.setPadding(new Insets(40));
		logInPanel.setStyle(
			"-fx-font-family: " + FONT_BODY + ";" +
			"-fx-background-color: linear-gradient(to bottom right, " + MIDNIGHT_BLUE + ", #3a1c3f, " + ROSE_PINK + ");");

		Label titleLabel = new Label("♪ Song Recommender");
		titleLabel.setStyle(
			"-fx-font-family: " + FONT_TITLE + ";" +
			"-fx-font-size: 56px;" +
			"-fx-font-weight: bold;" +
			"-fx-text-fill: " + CREAM + ";");

		Label subtitleLabel = new Label("Discover music that matches your mood~");
		subtitleLabel.setStyle(
			"-fx-font-family: " + FONT_ACCENT + ";" +
			"-fx-font-size: 22px;" +
			"-fx-text-fill: " + SOFT_PINK + ";");

		TabPane authorizeTabPane = new TabPane();
		authorizeTabPane.setMaxWidth(440);
		authorizeTabPane.setStyle(
			"-fx-background-color: " + CREAM + ";" +
			"-fx-background-radius: 12;" +
			"-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 20, 0, 0, 6);");

		Tab logInTab = new Tab("  Log In  ");
		logInTab.setClosable(false);
		logInTab.setContent(createLogInContent());

		Tab registerTab = new Tab("  Register  ");
		registerTab.setClosable(false);
		registerTab.setContent(createRegisterContent());

		authorizeTabPane.getTabs().addAll(logInTab, registerTab);
		authorizeTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
			if (loginErrorLabel != null) loginErrorLabel.setText("");
			if (registerErrorLabel != null) registerErrorLabel.setText("");
		});

		logInPanel.getChildren().addAll(titleLabel, subtitleLabel, authorizeTabPane);
		logInScene = new Scene(logInPanel);
	}

	private VBox createLogInContent() {
		VBox content = new VBox(16);
		content.setAlignment(Pos.CENTER);
		content.setPadding(new Insets(28));
		content.setStyle(
			"-fx-font-family: " + FONT_BODY + ";" +
			"-fx-background-color: " + CREAM + ";" +
			"-fx-background-radius: 10;");

		loginIdentifierField = new TextField();
		loginIdentifierField.setPromptText("User ID or Username");
		loginIdentifierField.setMaxWidth(340);
		loginIdentifierField.setStyle(inputStyle());

		loginPasswordField = new PasswordField();
		loginPasswordField.setPromptText("Password");
		loginPasswordField.setMaxWidth(340);
		loginPasswordField.setStyle(inputStyle());
		loginPasswordField.setOnAction(e -> handleLogIn(loginIdentifierField.getText(), loginPasswordField.getText()));

		Button logInButton = new Button("✦  Log In");
		logInButton.setStyle(primaryButtonStyle(MIDNIGHT_BLUE));
		logInButton.setMaxWidth(340);
		logInButton.setOnAction(e -> handleLogIn(loginIdentifierField.getText(), loginPasswordField.getText()));

		loginErrorLabel = new Label();
		loginErrorLabel.setWrapText(true);
		loginErrorLabel.setStyle("-fx-text-fill: " + ROSE_PINK + "; -fx-font-size: 14px;");

		content.getChildren().addAll(loginIdentifierField, loginPasswordField, logInButton, loginErrorLabel);
		return content;
	}

	private VBox createRegisterContent() {
		VBox content = new VBox(16);
		content.setAlignment(Pos.CENTER);
		content.setPadding(new Insets(28));
		content.setStyle(
			"-fx-font-family: " + FONT_BODY + ";" +
			"-fx-background-color: " + CREAM + ";" +
			"-fx-background-radius: 10;");

		registerUsernameField = new TextField();
		registerUsernameField.setPromptText("Username");
		registerUsernameField.setMaxWidth(340);
		registerUsernameField.setStyle(inputStyle());

		registerPasswordField = new PasswordField();
		registerPasswordField.setPromptText("Password (min 6 characters)");
		registerPasswordField.setMaxWidth(340);
		registerPasswordField.setStyle(inputStyle());
		registerPasswordField.setOnAction(e -> handleRegister(registerUsernameField.getText(), registerPasswordField.getText()));

		Button registerButton = new Button("✦  Register");
		registerButton.setStyle(primaryButtonStyle(ROSE_PINK));
		registerButton.setMaxWidth(340);
		registerButton.setOnAction(e -> handleRegister(registerUsernameField.getText(), registerPasswordField.getText()));

		registerErrorLabel = new Label();
		registerErrorLabel.setWrapText(true);
		registerErrorLabel.setStyle("-fx-text-fill: " + ROSE_PINK + "; -fx-font-size: 14px;");

		content.getChildren().addAll(registerUsernameField, registerPasswordField, registerButton, registerErrorLabel);
		return content;
	}

	// ─────────────────────────────────────────────────────────────────────────
	// HANDLERS
	// ─────────────────────────────────────────────────────────────────────────
	private void handleLogIn(String identifier, String password) {
		loginErrorLabel.setText("");
		if (!DatabaseConnector.getInstance().testConnection()) {
			loginErrorLabel.setText("Database connection unavailable. Please check your configuration.");
			return;
		}
		if (allSongs.isEmpty()) {
			allSongs = songRepository.loadAllSongs();
		}

		String trimmedId = identifier == null ? "" : identifier.trim();
		if (trimmedId.isEmpty() || password == null || password.isEmpty()) {
			loginErrorLabel.setText("Please enter your User ID/Username and password.");
			return;
		}

		Integer userId = resolveUserId(trimmedId);
		if (userId == null || !userRepository.doesUserExist(userId) || !userRepository.verifyUser(userId, password)) {
			loginErrorLabel.setText("Invalid credentials. Please check your ID/username and password.");
			return;
		}

		currentUserId = userId;
		currentUserName = userRepository.getUserName(currentUserId);
		userRatings = ratingRepository.loadAllRatings(currentUserId, allSongs);
		averageMood = moodRepository.loadAverageMood(currentUserId);
		loginPasswordField.clear();
		reloadMainScene();
		primaryStage.setScene(mainScene);
	}

	private Integer resolveUserId(String identifier) {
		try {
			return Integer.parseInt(identifier);
		} catch (NumberFormatException e) {
			return userRepository.findUserIdByUsername(identifier);
		}
	}

	private void handleRegister(String name, String password) {
		registerErrorLabel.setText("");
		if (!DatabaseConnector.getInstance().testConnection()) {
			registerErrorLabel.setText("Database connection unavailable. Please check your configuration.");
			return;
		}
		if (allSongs.isEmpty()) {
			allSongs = songRepository.loadAllSongs();
		}

		String trimmedName = name == null ? "" : name.trim();
		if (trimmedName.isEmpty()) {
			registerErrorLabel.setText("Please enter a username.");
			return;
		}
		if (trimmedName.length() > 100) {
			registerErrorLabel.setText("Username must be 100 characters or fewer.");
			return;
		}
		if (password == null || password.length() < 6) {
			registerErrorLabel.setText("Password must contain at least 6 characters.");
			return;
		}
		if (userRepository.isUsernameTaken(trimmedName)) {
			registerErrorLabel.setText("That username is already taken. Please choose another.");
			return;
		}

		int newId = userRepository.getNewUserId();
		if (!userRepository.saveUser(newId, trimmedName, password)) {
			registerErrorLabel.setText("Could not create account. Please try again.");
			return;
		}

		currentUserId = newId;
		currentUserName = trimmedName;
		userRatings = new HashMap<>();
		averageMood = null;
		registerPasswordField.clear();
		reloadMainScene();
		primaryStage.setScene(mainScene);
		showAlert(Alert.AlertType.INFORMATION, "Registration Successful",
				"Welcome, " + trimmedName + "!\nYour assigned User ID is: " + newId + "\nYou can log in with either your User ID or Username.");
	}

	// ─────────────────────────────────────────────────────────────────────────
	// MAIN SCENE
	// ─────────────────────────────────────────────────────────────────────────
	private void createMainScene() {
		BorderPane mainLayout = new BorderPane();

		HBox topBar = new HBox(20);
		topBar.setAlignment(Pos.CENTER_RIGHT);
		topBar.setPadding(new Insets(12, 18, 12, 18));
		topBar.setStyle(
			"-fx-font-family: " + FONT_BODY + ";" +
			"-fx-background-color: linear-gradient(to right, " + MIDNIGHT_BLUE + ", " + CHARCOAL + ");");

		welcomeLabel = new Label();
		welcomeLabel.setStyle(
			"-fx-font-family: " + FONT_ACCENT + ";" +
			"-fx-text-fill: " + SOFT_PINK + ";" +
			"-fx-font-size: 22px;" +
			"-fx-font-weight: bold;");

		Button logOutButton = new Button("Log Out  ✕");
		logOutButton.setStyle(primaryButtonStyle(ROSE_PINK));
		logOutButton.setOnAction(e -> handleLogOut());

		Region spacer = new Region();
		HBox.setHgrow(spacer, Priority.ALWAYS);
		topBar.getChildren().addAll(welcomeLabel, spacer, logOutButton);

		SplitPane splitPane = new SplitPane();
		splitPane.setDividerPositions(0.55);

		leftPanel = createChatbotPanel();
		rightTabPane = createRightTabPane();

		splitPane.getItems().addAll(leftPanel, rightTabPane);
		mainLayout.setTop(topBar);
		mainLayout.setCenter(splitPane);
		rightTabPane.getSelectionModel().select(0);
		mainScene = new Scene(mainLayout);
	}

	private void handleLogOut() {
		currentUserId = 0;
		currentUserName = null;
		userRatings = new HashMap<>();
		averageMood = null;
		if (loginErrorLabel != null) loginErrorLabel.setText("");
		if (registerErrorLabel != null) registerErrorLabel.setText("");
		if (loginPasswordField != null) loginPasswordField.clear();
		if (registerPasswordField != null) registerPasswordField.clear();
		primaryStage.setScene(logInScene);
	}

	private VBox createChatbotPanel() {
		VBox panel = new VBox(12);
		panel.setPadding(new Insets(18));
		panel.setStyle("-fx-font-family: " + FONT_BODY + "; -fx-background-color: " + CREAM + ";");

		Label chatTitle = new Label("✦ Mood Detector Chatbot");
		chatTitle.setStyle(
			"-fx-font-family: " + FONT_TITLE + ";" +
			"-fx-font-size: 32px;" +
			"-fx-font-weight: bold;" +
			"-fx-text-fill: " + MIDNIGHT_BLUE + ";");

		moodStatusLabel = new Label("Mood Profile: Tell me how you feel to personalize recommendations.");
		moodStatusLabel.setWrapText(true);
		moodStatusLabel.setStyle(
			"-fx-font-size: 13px;" +
			"-fx-text-fill: " + MUTED_TEXT + ";" +
			"-fx-background-color: " + WHITE + ";" +
			"-fx-padding: 6 10;" +
			"-fx-border-color: " + LIGHT_SKY + ";" +
			"-fx-border-radius: 6;" +
			"-fx-background-radius: 6;");

		chatArea = new TextArea();
		chatArea.setEditable(false);
		chatArea.setWrapText(true);
		chatArea.setPrefHeight(450);
		VBox.setVgrow(chatArea, Priority.ALWAYS);
		chatArea.setStyle(
			"-fx-font-size: 16px;" +
			"-fx-font-family: " + FONT_BODY + ";" +
			"-fx-background-color: " + WHITE + ";" +
			"-fx-border-color: " + LIGHT_SKY + ";" +
			"-fx-border-radius: 8;" +
			"-fx-background-radius: 8;" +
			"-fx-text-fill: " + DARK_TEXT + ";");

		HBox inputRow = new HBox(10);
		inputRow.setAlignment(Pos.CENTER_LEFT);

		userInputField = new TextField();
		userInputField.setPromptText("What's your mood today? ♪");
		userInputField.setStyle(inputStyle());
		userInputField.setOnAction(e -> detectMood());
		HBox.setHgrow(userInputField, Priority.ALWAYS);

		detectButton = new Button("Send  ➤");
		detectButton.setStyle(primaryButtonStyle(SKY_BLUE));
		detectButton.setOnAction(e -> detectMood());

		inputRow.getChildren().addAll(userInputField, detectButton);

		panel.getChildren().addAll(chatTitle, moodStatusLabel, chatArea, inputRow);
		return panel;
	}

	private TabPane createRightTabPane() {
		TabPane tabPane = new TabPane();
		tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
		tabPane.setStyle("-fx-font-family: " + FONT_BODY + "; -fx-background-color: " + CARD_BG + ";");

		Tab profileTab = new Tab("  ✦ For You  ");
		profileTab.setClosable(false);
		ScrollPane profileScroll = styledScrollPane();
		profileRecommendedSongsContainer = styledSongContainer();
		profileScroll.setContent(profileRecommendedSongsContainer);
		profileTab.setContent(profileScroll);

		Tab popularTab = new Tab("  ♫ Popular & Browse  ");
		popularTab.setClosable(false);
		VBox popularWrapper = new VBox(10);
		popularWrapper.setPadding(new Insets(12));
		popularWrapper.setStyle("-fx-background-color: " + CARD_BG + ";");

		HBox filterBar = new HBox(10);
		filterBar.setAlignment(Pos.CENTER_LEFT);
		searchField = new TextField();
		searchField.setPromptText("Search by title or artist...");
		searchField.setStyle(inputStyle() + "-fx-font-size: 14px;");
		searchField.textProperty().addListener((obs, oldVal, newVal) -> loadPopularSongs());
		HBox.setHgrow(searchField, Priority.ALWAYS);

		genreFilterCombo = new ComboBox<>();
		genreFilterCombo.getItems().addAll("ALL", "POP", "ROCK", "ROMANCE");
		genreFilterCombo.setValue("ALL");
		genreFilterCombo.setStyle(
			"-fx-font-family: " + FONT_BODY + ";" +
			"-fx-font-size: 14px;" +
			"-fx-background-color: " + WHITE + ";" +
			"-fx-border-color: " + LIGHT_SKY + ";" +
			"-fx-border-radius: 6;");
		genreFilterCombo.setOnAction(e -> loadPopularSongs());

		filterBar.getChildren().addAll(searchField, genreFilterCombo);

		ScrollPane popularScroll = styledScrollPane();
		popularSongsContainer = styledSongContainer();
		popularScroll.setContent(popularSongsContainer);
		VBox.setVgrow(popularScroll, Priority.ALWAYS);

		popularWrapper.getChildren().addAll(filterBar, popularScroll);
		popularTab.setContent(popularWrapper);

		Tab moodTab = new Tab("  ♪ Mood Picks  ");
		moodTab.setClosable(false);
		ScrollPane moodScroll = styledScrollPane();
		moodRecommendedSongsContainer = styledSongContainer();
		moodScroll.setContent(moodRecommendedSongsContainer);
		moodTab.setContent(moodScroll);

		tabPane.getTabs().addAll(profileTab, popularTab, moodTab);
		return tabPane;
	}

	private void reloadMainScene() {
		welcomeLabel.setText("Welcome, " + currentUserName + " (ID: " + currentUserId + ")  ♪");
		moodStatusLabel.setText(averageMood != null
				? formatMoodBadge("Avg Mood Profile", averageMood, false)
				: "Mood Profile: Tell me how you feel to personalize recommendations.");

		profileRecommendedSongsContainer.getChildren().clear();
		popularSongsContainer.getChildren().clear();
		moodRecommendedSongsContainer.getChildren().clear();
		chatArea.clear();
		if (searchField != null) searchField.clear();
		if (genreFilterCombo != null) genreFilterCombo.setValue("ALL");

		loadProfileRecommendations();
		loadPopularSongs();

		addChatMessage("Chatbot : Hello " + currentUserName
				+ "! I am your personal music assistant. Tell me how you're feeling and I'll recommend songs that match your mood!\n");
	}

	private void loadProfileRecommendations() {
		profileRecommendedSongsContainer.getChildren().clear();
		List<Song> generalRecommendations = engine.recommendGeneral(allSongs, userRatings, averageMood, 8);
		if (generalRecommendations.isEmpty()) {
			Label emptyLabel = new Label("No recommendations are available.");
			emptyLabel.setStyle(emptyLabelStyle());
			profileRecommendedSongsContainer.getChildren().add(emptyLabel);
		} else {
			for (Song song : generalRecommendations) {
				profileRecommendedSongsContainer.getChildren().add(createSongCard(song));
			}
		}
	}

	private void loadPopularSongs() {
		popularSongsContainer.getChildren().clear();
		String query = (searchField != null && searchField.getText() != null)
				? searchField.getText().trim().toLowerCase(Locale.ROOT)
				: "";
		String selectedGenre = (genreFilterCombo != null && genreFilterCombo.getValue() != null)
				? genreFilterCombo.getValue()
				: "ALL";

		if (!query.isEmpty() || !"ALL".equals(selectedGenre)) {
			List<Song> filtered = new ArrayList<>();
			for (Song song : allSongs) {
				boolean matchesGenre = "ALL".equals(selectedGenre) || song.getGenre().name().equals(selectedGenre);
				boolean matchesQuery = query.isEmpty()
						|| song.getTitle().toLowerCase(Locale.ROOT).contains(query)
						|| song.getArtist().toLowerCase(Locale.ROOT).contains(query);
				if (matchesGenre && matchesQuery) {
					filtered.add(song);
				}
			}
			filtered.sort((a, b) -> Double.compare(b.getAverageRating(), a.getAverageRating()));
			if (filtered.isEmpty()) {
				Label emptyLabel = new Label("No songs match your search/filter.");
				emptyLabel.setStyle(emptyLabelStyle());
				popularSongsContainer.getChildren().add(emptyLabel);
			} else {
				for (Song song : filtered) {
					popularSongsContainer.getChildren().add(createSongCard(song));
				}
			}
			return;
		}

		for (Genre genre : Genre.values()) {
			List<Song> popularSongs = engine.recommendPopular(allSongs, genre, 5);
			for (Song song : popularSongs) {
				popularSongsContainer.getChildren().add(createSongCard(song));
			}
		}
	}

	// ─────────────────────────────────────────────────────────────────────────
	// SONG CARD
	// ─────────────────────────────────────────────────────────────────────────
	private VBox createSongCard(Song song) {
		VBox card = new VBox(8);
		card.setStyle(
			"-fx-font-family: " + FONT_BODY + ";" +
			"-fx-background-color: " + WHITE + ";" +
			"-fx-padding: 14;" +
			"-fx-border-color: " + LIGHT_SKY + ";" +
			"-fx-border-width: 1.5;" +
			"-fx-border-radius: 10;" +
			"-fx-background-radius: 10;" +
			"-fx-effect: dropshadow(gaussian, rgba(91,155,213,0.18), 8, 0, 0, 3);");

		Label titleLabel = new Label("♪  " + song.getTitle());
		titleLabel.setWrapText(true);
		titleLabel.setStyle(
			"-fx-font-family: " + FONT_TITLE + ";" +
			"-fx-font-size: 24px;" +
			"-fx-font-weight: bold;" +
			"-fx-text-fill: " + MIDNIGHT_BLUE + ";");

		Label artistLabel = new Label("Artist :  " + song.getArtist());
		artistLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: " + MUTED_TEXT + ";");

		Label genreLabel = new Label("Genre :  " + song.getGenre());
		genreLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: " + MUTED_TEXT + ";");

		Label ratingLabel = new Label(formatAvgRating(song));
		ratingLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: " + ROSE_PINK + "; -fx-font-weight: bold;");

		HBox ratingBox = new HBox(10);
		ratingBox.setAlignment(Pos.CENTER_LEFT);

		Label rateLabel = new Label("Your Rating : ");
		rateLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: " + DARK_TEXT + ";");

		ComboBox<Integer> ratingCombo = new ComboBox<>();
		ratingCombo.getItems().addAll(0, 1, 2, 3, 4, 5);
		ratingCombo.setValue(userRatings.getOrDefault(song.getId(), 0));
		ratingCombo.setStyle(
			"-fx-font-family: " + FONT_BODY + ";" +
			"-fx-font-size: 14px;" +
			"-fx-background-color: " + CREAM + ";" +
			"-fx-border-color: " + LIGHT_SKY + ";" +
			"-fx-border-radius: 5;");

		Button saveRatingButton = new Button("Save ✓");
		saveRatingButton.setStyle(primaryButtonStyle(SKY_BLUE));
		saveRatingButton.setOnAction(e -> {
			Integer selected = ratingCombo.getValue();
			int newRating = selected != null ? selected : 0;
			int oldRating = userRatings.getOrDefault(song.getId(), 0);
			if (newRating == oldRating) {
				return;
			}
			if (newRating >= 1 && newRating <= 5) {
				userRatings.put(song.getId(), newRating);
				ratingRepository.saveRatings(currentUserId, userRatings);
				applySongRatingDelta(song, oldRating, newRating);
				ratingLabel.setText(formatAvgRating(song));
				addChatMessage("Chatbot : Rating (" + newRating + "/5) saved for " + song.getTitle() + ".\n");
			} else if (newRating == 0 && oldRating > 0) {
				userRatings.remove(song.getId());
				ratingRepository.saveRatings(currentUserId, userRatings);
				applySongRatingDelta(song, oldRating, 0);
				ratingLabel.setText(formatAvgRating(song));
				addChatMessage("Chatbot : Rating removed for " + song.getTitle() + ".\n");
			}
			loadProfileRecommendations();
		});

		ratingBox.getChildren().addAll(rateLabel, ratingCombo, saveRatingButton);

		Button playButton = new Button("▶  Play on YouTube");
		playButton.setStyle(primaryButtonStyle(ROSE_PINK));
		String youtubeUrl = song.getYoutubeUrl();
		playButton.setOnAction(e -> {
			if (isSafeWebUrl(youtubeUrl)) {
				getHostServices().showDocument(youtubeUrl);
			} else {
				addChatMessage("[ERROR] No valid YouTube URL is available for this song.\n");
			}
		});

		card.getChildren().addAll(titleLabel, artistLabel, genreLabel, ratingLabel, ratingBox, playButton);
		return card;
	}

	private String formatAvgRating(Song song) {
		return "Avg Rating :  " + String.format("%.1f", song.getAverageRating()) + " / 5 (" + song.getRatingCount() + " ratings)";
	}

	private void applySongRatingDelta(Song song, int oldRating, int newRating) {
		double newTotal = song.getTotalRating();
		int newCount = song.getRatingCount();

		if (oldRating == 0 && newRating > 0) {
			newTotal += newRating;
			newCount += 1;
		} else if (oldRating > 0 && newRating > 0) {
			newTotal += (newRating - oldRating);
		} else if (oldRating > 0 && newRating == 0) {
			newTotal = Math.max(0, newTotal - oldRating);
			newCount = Math.max(0, newCount - 1);
		}

		songRepository.updateSongAverageRating(song.getId(), newTotal, newCount);
		song.setAverageRating(newTotal, newCount);
		for (Song s : allSongs) {
			if (s.getId() == song.getId()) {
				s.setAverageRating(newTotal, newCount);
				break;
			}
		}
	}

	private static boolean isSafeWebUrl(String url) {
		if (url == null || url.isBlank()) {
			return false;
		}
		try {
			URI uri = URI.create(url.trim());
			String scheme = uri.getScheme();
			return "https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme);
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

	// ─────────────────────────────────────────────────────────────────────────
	// MOOD DETECTION (ASYNC)
	// ─────────────────────────────────────────────────────────────────────────
	private void detectMood() {
		String userInput = userInputField.getText().trim();
		if (userInput.isEmpty()) {
			addChatMessage("[ERROR] Please enter how you're feeling.\n");
			return;
		}

		userInputField.clear();
		userInputField.setDisable(true);
		detectButton.setDisable(true);
		detectButton.setText("Analyzing...");

		addChatMessage("You : " + userInput + "\n");
		addChatMessage("Chatbot : Detecting your mood...\n");

		Task<Mood> task = new Task<>() {
			@Override
			protected Mood call() {
				Mood detected = moodDetector.detect(userInput);
				if (detected != null) {
					moodRepository.saveMood(currentUserId, detected, System.currentTimeMillis());
					averageMood = moodRepository.loadAverageMood(currentUserId);
				}
				return detected;
			}
		};

		task.setOnSucceeded(event -> {
			Mood currentMood = task.getValue();
			boolean usedFallback = (moodDetector instanceof GeminiMoodDetector)
					&& ((GeminiMoodDetector) moodDetector).isLastUsedFallback();

			if (currentMood != null) {
				moodStatusLabel.setText(formatMoodBadge("Detected Mood", currentMood, usedFallback));
				addChatMessage("Chatbot : Based on your mood"
						+ (usedFallback ? " (local analyzer)" : "")
						+ ", here are songs I recommend for you :\n");

				List<Song> moodRecommendations = engine.recommendByMood(allSongs, userRatings, currentMood, averageMood, 6);
				moodRecommendedSongsContainer.getChildren().clear();

				if (moodRecommendations.isEmpty()) {
					addChatMessage("Chatbot : No recommendations are available at this moment.\n");
					Label emptyLabel = new Label("No mood-based recommendations are available.\n");
					emptyLabel.setStyle(emptyLabelStyle());
					moodRecommendedSongsContainer.getChildren().add(emptyLabel);
				} else {
					for (Song song : moodRecommendations) {
						moodRecommendedSongsContainer.getChildren().add(createSongCard(song));
						addChatMessage(" -> " + song.getTitle() + " by " + song.getArtist() + "\n");
					}
					rightTabPane.getSelectionModel().select(2);
				}
				loadProfileRecommendations();
			} else {
				addChatMessage("[ERROR] Sorry, I couldn't recognize your mood. Please try again.\n");
			}
			addChatMessage("Chatbot : Enjoy listening! Tell me how you feel anytime.\n");
			resetInputControls();
		});

		task.setOnFailed(event -> {
			addChatMessage("[ERROR] Failed to analyze mood. Please try again.\n");
			resetInputControls();
		});

		Thread worker = new Thread(task, "mood-detector-worker");
		worker.setDaemon(true);
		worker.start();
	}

	private void resetInputControls() {
		userInputField.setDisable(false);
		detectButton.setDisable(false);
		detectButton.setText("Send  ➤");
		userInputField.requestFocus();
	}

	private String formatMoodBadge(String label, Mood mood, boolean fallback) {
		return String.format("%s%s — Energy: %.2f | Dance: %.2f | Positivity: %.2f | Tempo: %.0f BPM",
				label, fallback ? " (Offline Heuristic)" : "",
				mood.getEnergy(), mood.getDanceability(), mood.getPositivity(), mood.getTempo());
	}

	private void addChatMessage(String message) {
		chatArea.appendText(message);
	}

	private void showAlert(Alert.AlertType type, String title, String content) {
		Alert alert = new Alert(type);
		alert.setTitle(title);
		alert.setHeaderText(null);
		alert.setContentText(content);
		alert.showAndWait();
	}

	// ─────────────────────────────────────────────────────────────────────────
	// STYLE HELPERS
	// ─────────────────────────────────────────────────────────────────────────
	private String inputStyle() {
		return  "-fx-font-family: " + FONT_BODY + ";" +
				"-fx-font-size: 18px;" +
				"-fx-padding: 8 12;" +
				"-fx-background-color: " + WHITE + ";" +
				"-fx-border-color: " + LIGHT_SKY + ";" +
				"-fx-border-radius: 8;" +
				"-fx-background-radius: 8;" +
				"-fx-text-fill: " + DARK_TEXT + ";";
	}

	private String primaryButtonStyle(String bgColor) {
		return  "-fx-font-family: " + FONT_BODY + ";" +
				"-fx-font-size: 18px;" +
				"-fx-font-weight: bold;" +
				"-fx-background-color: " + bgColor + ";" +
				"-fx-text-fill: " + WHITE + ";" +
				"-fx-background-radius: 8;" +
				"-fx-padding: 8 18;" +
				"-fx-cursor: hand;";
	}

	private ScrollPane styledScrollPane() {
		ScrollPane sp = new ScrollPane();
		sp.setFitToWidth(true);
		sp.setStyle("-fx-background-color: transparent; -fx-background: " + CARD_BG + ";");
		return sp;
	}

	private VBox styledSongContainer() {
		VBox box = new VBox(12);
		box.setPadding(new Insets(16));
		box.setStyle("-fx-font-family: " + FONT_BODY + "; -fx-background-color: " + CARD_BG + ";");
		return box;
	}

	private String emptyLabelStyle() {
		return  "-fx-font-family: " + FONT_ACCENT + ";" +
				"-fx-font-size: 18px;" +
				"-fx-text-fill: " + MUTED_TEXT + ";" +
				"-fx-padding: 20;";
	}

	public static void main(String[] args) {
		launch(args);
	}
}
