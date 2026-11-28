package org.example.service;

import org.example.model.Preconditions;
import org.example.model.exception.ValidationException;
import org.example.model.value.HashedPassword;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordHasher {
  public static final int MIN_LENGTH = 8;
  private static final int SALT_BYTES = 16;
  private final SecureRandom random = new SecureRandom();

  public HashedPassword hash(String plainPassword) {
    Preconditions.requireText(plainPassword, "A password must be set.");
    if (plainPassword.length() < MIN_LENGTH) {
      throw new ValidationException(
          "Password must be at least " + MIN_LENGTH + " characters long.");
    }
    byte[] salt = new byte[SALT_BYTES];
    // Unique random salt ensures identical passwords produce different hashes against rainbow tables.
    random.nextBytes(salt);
    return new HashedPassword(encode(salt) + ":" + encode(digest(salt, plainPassword)));
  }

  public boolean matches(String plainPassword, HashedPassword stored) {
    String[] parts = stored.getValue().split(":");
    byte[] salt = Base64.getDecoder().decode(parts[0]);
    return encode(digest(salt, plainPassword)).equals(parts[1]);
  }

  private static byte[] digest(byte[] salt, String plainPassword) {
    try {
      MessageDigest sha = MessageDigest.getInstance("SHA-256");
      sha.update(salt);
      return sha.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException("SHA-256 is not available", exception);
    }
  }

  private static String encode(byte[] bytes) {
    return Base64.getEncoder().encodeToString(bytes);
  }
}
