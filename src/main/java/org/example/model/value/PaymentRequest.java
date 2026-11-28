package org.example.model.value;

public final class PaymentRequest {
  private final String orderId;
  private final Money amount;

  public PaymentRequest(String orderId, Money amount) {
    this.orderId = orderId;
    this.amount = amount;
  }

  public String getOrderId() {
    return orderId;
  }

  public Money getAmount() {
    return amount;
  }
}
