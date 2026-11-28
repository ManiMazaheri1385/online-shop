package org.example.model.value;

import org.example.model.value.Money;
import org.example.model.value.Quantity;

public class OrderItem {
  private final String productId;
  private final String productName;
  private final Money unitPrice;
  private final Quantity quantity;

  public OrderItem(String productId, String productName, Money unitPrice, Quantity quantity) {
    this.productId = productId;
    this.productName = productName;
    this.unitPrice = unitPrice;
    this.quantity = quantity;
  }

  public Money subtotal() {
    return unitPrice.times(quantity.getValue());
  }

  public String getProductId() {
    return productId;
  }

  public String getProductName() {
    return productName;
  }

  public Money getUnitPrice() {
    return unitPrice;
  }

  public Quantity getQuantity() {
    return quantity;
  }
}
