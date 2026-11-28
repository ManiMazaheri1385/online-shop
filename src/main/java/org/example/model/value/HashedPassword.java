package org.example.model.value;

import java.util.Objects;

public final class HashedPassword {
  private final String value;

  public HashedPassword(String value) {
    this.value = Objects.requireNonNull(value);
  }

  public String getValue() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof HashedPassword && ((HashedPassword) other).value.equals(value);
  }

  @Override
  public int hashCode() {
    return value.hashCode();
  }
}
