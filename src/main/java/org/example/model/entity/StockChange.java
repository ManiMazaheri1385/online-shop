package org.example.model.entity;

import org.example.model.IdGenerator;

import java.time.LocalDateTime;

public class StockChange {
  private final String id;
  private final String productId;
  private final int delta;
  private final int resultingStock;
  private final String performedBy;
  private final LocalDateTime changedAt;

  public StockChange(String productId, int delta, int resultingStock, String performedBy) {
    this.id = IdGenerator.next("STK");
    this.productId = productId;
    this.delta = delta;
    this.resultingStock = resultingStock;
    this.performedBy = performedBy;
    this.changedAt = LocalDateTime.now();
  }

  public String getId() {
    return id;
  }

  public String getProductId() {
    return productId;
  }

  public int getDelta() {
    return delta;
  }

  public int getResultingStock() {
    return resultingStock;
  }

  public String getPerformedBy() {
    return performedBy;
  }

  public LocalDateTime getChangedAt() {
    return changedAt;
  }
}
