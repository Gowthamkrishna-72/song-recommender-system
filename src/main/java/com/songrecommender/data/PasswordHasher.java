package com.songrecommender.data;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Secure password hasher using PBKDF2WithHmacSHA256 with per-user random salts.
 * Includes constant-time verification and backward-compatible verification for legacy SHA-256 hashes.
 */
public class PasswordHasher {
	private static final String PREFIX = "pbkdf2";
	private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
	private static final int ITERATIONS = 120_000;
	private static final int SALT_BYTES = 16;
	private static final int KEY_BITS = 256;
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	public String hash(String password) {
		if (password == null) {
			throw new IllegalArgumentException("Password must not be null");
		}
		byte[] salt = new byte[SALT_BYTES];
		SECURE_RANDOM.nextBytes(salt);
		byte[] derived = pbkdf2(password.toCharArray(), salt, ITERATIONS, KEY_BITS);
		return PREFIX + "$" + ITERATIONS + "$"
				+ Base64.getEncoder().encodeToString(salt) + "$"
				+ Base64.getEncoder().encodeToString(derived);
	}

	public boolean verify(String password, String storedHash) {
		if (password == null || storedHash == null || storedHash.isEmpty()) {
			return false;
		}
		if (storedHash.startsWith(PREFIX + "$")) {
			String[] parts = storedHash.split("\\$");
			if (parts.length != 4) {
				return false;
			}
			try {
				int iterations = Integer.parseInt(parts[1]);
				if (iterations <= 0) {
					return false;
				}
				byte[] salt = Base64.getDecoder().decode(parts[2]);
				byte[] expectedHash = Base64.getDecoder().decode(parts[3]);
				byte[] actualHash = pbkdf2(password.toCharArray(), salt, iterations, expectedHash.length * 8);
				return MessageDigest.isEqual(expectedHash, actualHash);
			} catch (IllegalArgumentException e) {
				return false;
			}
		}
		// Legacy unsalted SHA-256 hex compatibility for existing accounts
		String legacyHash = legacySha256Hex(password);
		return MessageDigest.isEqual(
				legacyHash.getBytes(StandardCharsets.UTF_8),
				storedHash.getBytes(StandardCharsets.UTF_8));
	}

	public boolean needsRehash(String storedHash) {
		return storedHash == null || !storedHash.startsWith(PREFIX + "$" + ITERATIONS + "$");
	}

	private static byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyBits) {
		PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyBits);
		try {
			SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITHM);
			return skf.generateSecret(spec).getEncoded();
		} catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
			throw new IllegalStateException("PBKDF2WithHmacSHA256 unavailable", e);
		} finally {
			spec.clearPassword();
		}
	}

	private static String legacySha256Hex(String password) {
		try {
			MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
			byte[] encodedHash = messageDigest.digest(password.getBytes(StandardCharsets.UTF_8));
			StringBuilder hexString = new StringBuilder(encodedHash.length * 2);
			for (byte bit : encodedHash) {
				String hex = Integer.toHexString(0xFF & bit);
				if (hex.length() == 1) {
					hexString.append('0');
				}
				hexString.append(hex);
			}
			return hexString.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 unavailable", e);
		}
	}
}
