package com.songrecommender.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads application configuration from environment variables, Java system properties,
 * and an optional local .env file without storing secrets in source code.
 */
public final class AppConfig {
	private static final Map<String, String> DOT_ENV = loadDotEnv();

	private AppConfig() {
	}

	private static Map<String, String> loadDotEnv() {
		Path envPath = Paths.get(".env");
		if (!Files.isRegularFile(envPath)) {
			return Collections.emptyMap();
		}
		Map<String, String> values = new HashMap<>();
		try (BufferedReader reader = Files.newBufferedReader(envPath, StandardCharsets.UTF_8)) {
			String line;
			while ((line = reader.readLine()) != null) {
				String trimmed = line.trim();
				if (trimmed.isEmpty() || trimmed.startsWith("#")) {
					continue;
				}
				int eqIndex = trimmed.indexOf('=');
				if (eqIndex <= 0) {
					continue;
				}
				String key = trimmed.substring(0, eqIndex).trim();
				String val = trimmed.substring(eqIndex + 1).trim();
				if ((val.startsWith("\"") && val.endsWith("\"")) || (val.startsWith("'") && val.endsWith("'"))) {
					if (val.length() >= 2) {
						val = val.substring(1, val.length() - 1);
					}
				}
				values.put(key, val);
			}
		} catch (IOException e) {
			System.err.println("[WARN] Could not read .env file: " + e.getMessage());
		}
		return Collections.unmodifiableMap(values);
	}

	public static String get(String key, String defaultValue) {
		String sysProp = System.getProperty(key);
		if (sysProp != null && !sysProp.isBlank()) {
			return sysProp.trim();
		}
		String envVal = System.getenv(key);
		if (envVal != null && !envVal.isBlank()) {
			return envVal.trim();
		}
		String dotEnvVal = DOT_ENV.get(key);
		if (dotEnvVal != null && !dotEnvVal.isBlank()) {
			return dotEnvVal.trim();
		}
		return defaultValue;
	}

	public static String getDbUrl() {
		String explicitUrl = get("DB_URL", "");
		if (!explicitUrl.isEmpty()) {
			return explicitUrl;
		}
		String host = get("DB_HOST", "localhost");
		String port = get("DB_PORT", "3306");
		String dbName = get("DB_NAME", "song_recommender");
		return "jdbc:mysql://" + host + ":" + port + "/" + dbName + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
	}

	public static String getDbUser() {
		return get("DB_USER", "");
	}

	public static String getDbPassword() {
		return get("DB_PASSWORD", "");
	}

	public static String getGeminiApiKey() {
		return get("GEMINI_API_KEY", "");
	}

	public static String getGeminiModel() {
		return get("GEMINI_MODEL", "gemini-2.5-flash");
	}
}
