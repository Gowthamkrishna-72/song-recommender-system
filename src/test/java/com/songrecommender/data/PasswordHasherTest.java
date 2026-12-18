package com.songrecommender.data;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {

	private final PasswordHasher hasher = new PasswordHasher();

	@Test
	void hashUsesSaltedPbkdf2AndFitsColumnLimit() {
		String h1 = hasher.hash("SecretPass123!");
		String h2 = hasher.hash("SecretPass123!");

		assertNotNull(h1);
		assertTrue(h1.startsWith("pbkdf2$120000$"));
		assertTrue(h1.length() <= 100, "Hash length must fit VARCHAR(100): " + h1.length());
		assertNotEquals(h1, h2, "Salts must be unique per hash");
		assertTrue(hasher.verify("SecretPass123!", h1));
		assertFalse(hasher.verify("WrongPass", h1));
		assertFalse(hasher.needsRehash(h1));
	}

	@Test
	void verifiesLegacySha256AndFlagsForRehash() throws Exception {
		MessageDigest md = MessageDigest.getInstance("SHA-256");
		byte[] digest = md.digest("legacy123".getBytes(StandardCharsets.UTF_8));
		StringBuilder hex = new StringBuilder();
		for (byte b : digest) {
			String h = Integer.toHexString(0xFF & b);
			if (h.length() == 1) hex.append('0');
			hex.append(h);
		}
		String legacyHash = hex.toString();

		assertTrue(hasher.verify("legacy123", legacyHash));
		assertFalse(hasher.verify("wrong", legacyHash));
		assertTrue(hasher.needsRehash(legacyHash));
	}

	@Test
	void rejectsNullOrMalformedHashesSafely() {
		assertFalse(hasher.verify(null, "pbkdf2$120000$abc$def"));
		assertFalse(hasher.verify("pass", null));
		assertFalse(hasher.verify("pass", ""));
		assertFalse(hasher.verify("pass", "pbkdf2$invalid"));
		assertFalse(hasher.verify("pass", "pbkdf2$-1$abc$def"));
	}
}
