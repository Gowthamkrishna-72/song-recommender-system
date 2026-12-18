package com.songrecommender.api;

import com.songrecommender.model.Mood;

public interface MoodDetector {
	Mood detect(String userInput);
}
