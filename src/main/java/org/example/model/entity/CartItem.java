package org.example.model.entity;

import org.example.model.value.Money;
import org.example.model.value.Quantity;

public class CartItem {
  private final Product product;
  private Quantity quantity;

  public CartItem(Product product, Quantity quantity) {
    this.product = product;
    this.quantity = quantity;
  }

  public void increaseBy(Quantity extra) {
    this.quantity = quantity.plus(extra);
  }

  public void changeTo(Quantity newQuantity) {
    this.quantity = newQuantity;
  }

  public Money subtotal() {
    return product.getPrice().times(quantity.getValue());
  }

  public Product getProduct() {
    return product;
  }

  public Quantity getQuantity() {
    return quantity;
  }
}
