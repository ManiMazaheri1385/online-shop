package org.example.model.enums;

public enum OrderStatus {
  PENDING_PAYMENT("Pending payment"),
  PAID("Paid"),
  PAYMENT_FAILED("Payment failed");

  private final String displayName;

  OrderStatus(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }
}
