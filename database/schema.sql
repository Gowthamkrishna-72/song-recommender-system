-- Song Recommender System - MySQL Schema
-- Compatible with MySQL 8.0+

CREATE DATABASE IF NOT EXISTS song_recommender
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE song_recommender;

CREATE TABLE IF NOT EXISTS users (
  user_id INT NOT NULL PRIMARY KEY,
  username VARCHAR(100) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_users_username (username)
);

CREATE TABLE IF NOT EXISTS songs (
  song_id INT NOT NULL PRIMARY KEY,
  title VARCHAR(150) NOT NULL,
  artist VARCHAR(150) NOT NULL,
  genre VARCHAR(50) NOT NULL,
  energy DOUBLE NOT NULL,
  danceability DOUBLE NOT NULL,
  positivity DOUBLE NOT NULL,
  tempo DOUBLE NOT NULL,
  total_rating DOUBLE NOT NULL DEFAULT 0,
  rating_count INT NOT NULL DEFAULT 0,
  youtube_url VARCHAR(255),
  INDEX idx_songs_genre (genre),
  INDEX idx_songs_title (title)
);

CREATE TABLE IF NOT EXISTS ratings (
  user_id INT NOT NULL,
  song_id INT NOT NULL,
  rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
  PRIMARY KEY (user_id, song_id),
  CONSTRAINT fk_ratings_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
  CONSTRAINT fk_ratings_song FOREIGN KEY (song_id) REFERENCES songs(song_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS mood_history (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  energy DOUBLE NOT NULL,
  danceability DOUBLE NOT NULL,
  positivity DOUBLE NOT NULL,
  tempo INT NOT NULL,
  timestamp BIGINT NOT NULL,
  INDEX idx_mood_user_time (user_id, timestamp),
  CONSTRAINT fk_mood_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);
