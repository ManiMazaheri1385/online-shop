package org.example.model;

import org.example.model.exception.ValidationException;

public final class Preconditions {
  private Preconditions() {
  }

  public static String requireText(String value, String message) {
    if (value == null || value.isBlank()) {
      throw new ValidationException(message);
    }
    return value.trim();
  }
}
