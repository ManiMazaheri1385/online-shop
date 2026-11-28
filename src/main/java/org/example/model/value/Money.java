package org.example.model.value;

import org.example.model.exception.ValidationException;

import java.util.Objects;

public final class Money implements Comparable<Money> {
  public static final Money ZERO = new Money(0);

  private final long amount;

  private Money(long amount) {
    this.amount = amount;
  }

  public static Money of(long amount) {
    if (amount < 0) {
      throw new ValidationException("A price or amount must not be negative.");
    }
    return new Money(amount);
  }

  public Money plus(Money other) {
    return new Money(amount + other.amount);
  }

  public Money times(int factor) {
    return of(amount * factor);
  }

  public long getAmount() {
    return amount;
  }

  @Override
  public int compareTo(Money other) {
    return Long.compare(amount, other.amount);
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof Money && ((Money) other).amount == amount;
  }

  @Override
  public int hashCode() {
    return Objects.hash(amount);
  }

  @Override
  public String toString() {
    return String.format("%,d Toman", amount);
  }
}
