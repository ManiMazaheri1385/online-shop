package org.example.model.value;

public final class PaymentResult {
  private final String transactionId;
  private final boolean confirmed;
  private final Money paidAmount;

  public PaymentResult(String transactionId, boolean confirmed, Money paidAmount) {
    this.transactionId = transactionId;
    this.confirmed = confirmed;
    this.paidAmount = paidAmount;
  }

  public String getTransactionId() {
    return transactionId;
  }

  public boolean isConfirmed() {
    return confirmed;
  }

  public Money getPaidAmount() {
    return paidAmount;
  }
}
