package com.songrecommender.api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.songrecommender.config.AppConfig;
import com.songrecommender.model.Mood;

/**
 * Detects user mood audio features using Google Gemini API, with safe JSON construction
 * and a local keyword-based fallback when the API key is unconfigured or offline.
 */
public class GeminiMoodDetector implements MoodDetector {
	private static final Duration TIMEOUT = Duration.ofSeconds(15);
	private final HttpClient httpClient;
	private boolean lastUsedFallback;

	public GeminiMoodDetector() {
		this.httpClient = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
	}

	public boolean isLastUsedFallback() {
		return lastUsedFallback;
	}

	@Override
	public Mood detect(String text) {
		if (text == null || text.isBlank()) {
			return null;
		}
		String apiKey = AppConfig.getGeminiApiKey();
		if (apiKey.isEmpty()) {
			System.err.println("[INFO] GEMINI_API_KEY not configured; using local mood heuristic.");
			lastUsedFallback = true;
			return detectHeuristic(text);
		}

		try {
			String model = AppConfig.getGeminiModel();
			String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/" + model
					+ ":generateContent?key=" + apiKey;

			String requestBody = buildRequestJson(text);
			HttpRequest request = HttpRequest.newBuilder()
					.uri(URI.create(endpoint))
					.timeout(TIMEOUT)
					.header("Content-Type", "application/json")
					.POST(HttpRequest.BodyPublishers.ofString(requestBody))
					.build();

			HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() != 200) {
				System.err.println("[WARN] Gemini API returned HTTP " + response.statusCode() + "; using local mood heuristic.");
				lastUsedFallback = true;
				return detectHeuristic(text);
			}

			JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
			if (root.has("candidates") && root.getAsJsonArray("candidates").size() > 0) {
				String moodText = root.getAsJsonArray("candidates").get(0).getAsJsonObject()
						.getAsJsonObject("content")
						.getAsJsonArray("parts").get(0).getAsJsonObject()
						.get("text").getAsString();

				JsonObject json = JsonParser.parseString(moodText).getAsJsonObject();
				Mood mood = new Mood();
				mood.setEnergy(clamp(json.has("energy") ? json.get("energy").getAsDouble() : 0.5, 0.0, 1.0));
				mood.setDanceability(clamp(json.has("danceability") ? json.get("danceability").getAsDouble() : 0.5, 0.0, 1.0));
				mood.setPositivity(clamp(json.has("positivity") ? json.get("positivity").getAsDouble() : 0.5, 0.0, 1.0));
				mood.setTempo(clamp(json.has("tempo") ? json.get("tempo").getAsDouble() : 120.0, 40.0, 220.0));
				lastUsedFallback = false;
				return mood;
			}
		} catch (Exception e) {
			System.err.println("[WARN] Gemini mood detection failed (" + e.getClass().getSimpleName() + "); using local mood heuristic.");
		}
		lastUsedFallback = true;
		return detectHeuristic(text);
	}

	private String buildRequestJson(String userText) {
		JsonObject part = new JsonObject();
		part.addProperty("text",
				"Analyze user's mood and return JSON object with fields energy, danceability, positivity (between 0 and 1) and tempo (>0). User input: "
						+ userText);

		JsonArray parts = new JsonArray();
		parts.add(part);

		JsonObject content = new JsonObject();
		content.add("parts", parts);

		JsonArray contents = new JsonArray();
		contents.add(content);

		JsonObject properties = new JsonObject();
		properties.add("energy", numberType());
		properties.add("danceability", numberType());
		properties.add("positivity", numberType());
		properties.add("tempo", numberType());

		JsonArray required = new JsonArray();
		required.add("energy");
		required.add("danceability");
		required.add("positivity");
		required.add("tempo");

		JsonObject schema = new JsonObject();
		schema.addProperty("type", "object");
		schema.add("properties", properties);
		schema.add("required", required);

		JsonObject generationConfig = new JsonObject();
		generationConfig.addProperty("temperature", 0.2);
		generationConfig.addProperty("responseMimeType", "application/json");
		generationConfig.add("responseJsonSchema", schema);

		JsonObject payload = new JsonObject();
		payload.add("contents", contents);
		payload.add("generationConfig", generationConfig);
		return payload.toString();
	}

	private static JsonObject numberType() {
		JsonObject obj = new JsonObject();
		obj.addProperty("type", "number");
		return obj;
	}

	/**
	 * Local keyword-based heuristic fallback when Gemini API is unavailable or unconfigured.
	 */
	public static Mood detectHeuristic(String text) {
		String lower = text.toLowerCase(Locale.ROOT);
		double energy = 0.5;
		double danceability = 0.5;
		double positivity = 0.5;
		double tempo = 110.0;

		if (containsAny(lower, "happy", "joy", "excited", "great", "awesome", "party", "dance", "energetic", "pump", "celebrat")) {
			energy = 0.85;
			danceability = 0.82;
			positivity = 0.88;
			tempo = 128.0;
		} else if (containsAny(lower, "sad", "down", "lonely", "depressed", "cry", "heartbreak", "blue", "miss", "upset")) {
			energy = 0.25;
			danceability = 0.30;
			positivity = 0.18;
			tempo = 76.0;
		} else if (containsAny(lower, "angry", "mad", "furious", "rage", "frustrated", "intense", "rock", "workout", "gym")) {
			energy = 0.92;
			danceability = 0.55;
			positivity = 0.35;
			tempo = 142.0;
		} else if (containsAny(lower, "calm", "relax", "chill", "peace", "sleep", "tired", "study", "focus", "quiet")) {
			energy = 0.28;
			danceability = 0.42;
			positivity = 0.55;
			tempo = 82.0;
		} else if (containsAny(lower, "love", "romantic", "romance", "crush", "date", "sweet", "adore")) {
			energy = 0.48;
			danceability = 0.58;
			positivity = 0.78;
			tempo = 95.0;
		}
		return new Mood(energy, danceability, positivity, tempo);
	}

	private static boolean containsAny(String text, String... keywords) {
		for (String kw : keywords) {
			if (text.contains(kw)) {
				return true;
			}
		}
		return false;
	}

	private static double clamp(double value, double min, double max) {
		return Math.max(min, Math.min(max, value));
	}
}
