package org.example.model.value;

import org.example.model.exception.ValidationException;

public final class ReviewText {
  public static final int MAX_LENGTH = 500;

  private final String value;

  private ReviewText(String value) {
    this.value = value;
  }

  public static ReviewText of(String raw) {
    if (raw == null || raw.isBlank()) {
      throw new ValidationException("Review text must not be blank.");
    }
    String text = raw.trim();
    if (text.length() > MAX_LENGTH) {
      throw new ValidationException(
          "Review text must not be longer than " + MAX_LENGTH + " characters.");
    }
    return new ReviewText(text);
  }

  public String getValue() {
    return value;
  }
}
