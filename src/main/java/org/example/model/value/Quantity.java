package org.example.model.value;

import org.example.model.exception.ValidationException;

public final class Quantity {
  public static final int MINIMUM = 1;

  private final int value;

  private Quantity(int value) {
    this.value = value;
  }

  public static Quantity of(int value) {
    if (value < MINIMUM) {
      throw new ValidationException("Quantity must be at least " + MINIMUM + ".");
    }
    return new Quantity(value);
  }

  public Quantity plus(Quantity other) {
    return new Quantity(value + other.value);
  }

  public int getValue() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof Quantity && ((Quantity) other).value == value;
  }

  @Override
  public int hashCode() {
    return Integer.hashCode(value);
  }

  @Override
  public String toString() {
    return String.valueOf(value);
  }
}
