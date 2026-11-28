package org.example.model.value;

import org.example.model.exception.ValidationException;

public final class RatingScore {
  public static final int MIN = 1;
  public static final int MAX = 5;

  private final int value;

  private RatingScore(int value) {
    this.value = value;
  }

  public static RatingScore of(int value) {
    if (value < MIN || value > MAX) {
      throw new ValidationException("A rating must be between " + MIN + " and " + MAX + ".");
    }
    return new RatingScore(value);
  }

  public int getValue() {
    return value;
  }
}
