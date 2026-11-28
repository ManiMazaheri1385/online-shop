package org.example.model.entity;

import org.example.model.IdGenerator;
import org.example.model.enums.PaymentStatus;
import org.example.model.value.Money;

import java.time.LocalDateTime;

public class Payment {
  private final String id;
  private final String orderId;
  private final Money amount;
  private final LocalDateTime createdAt;
  private PaymentStatus status = PaymentStatus.PENDING;
  private String transactionId;

  public Payment(String orderId, Money amount) {
    this.id = IdGenerator.next("PAY");
    this.orderId = orderId;
    this.amount = amount;
    this.createdAt = LocalDateTime.now();
  }

  public void markSuccessful(String transactionId) {
    this.status = PaymentStatus.SUCCESSFUL;
    this.transactionId = transactionId;
  }

  public void markFailed(String transactionId) {
    this.status = PaymentStatus.FAILED;
    this.transactionId = transactionId;
  }

  public boolean isSuccessful() {
    return status == PaymentStatus.SUCCESSFUL;
  }

  public String getId() {
    return id;
  }

  public String getOrderId() {
    return orderId;
  }

  public Money getAmount() {
    return amount;
  }

  public PaymentStatus getStatus() {
    return status;
  }

  public String getTransactionId() {
    return transactionId;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }
}
