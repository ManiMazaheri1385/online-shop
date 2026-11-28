package org.example.model.entity;

import org.example.model.IdGenerator;
import org.example.model.exception.NotFoundException;
import org.example.model.value.Money;
import org.example.model.value.Quantity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class Cart {
  private final String id;
  private final String ownerId;
  private final List<CartItem> items = new ArrayList<>();

  public Cart(String ownerId) {
    this.id = IdGenerator.next("CRT");
    this.ownerId = ownerId;
  }

  public void addProduct(Product product, Quantity quantity) {
    Optional<CartItem> existing = findItem(product.getId());
    if (existing.isPresent()) {
      existing.get().increaseBy(quantity);
    } else {
      items.add(new CartItem(product, quantity));
    }
  }

  public void changeQuantity(String productId, Quantity quantity) {
    requireItem(productId).changeTo(quantity);
  }

  public void removeProduct(String productId) {
    items.remove(requireItem(productId));
  }

  public void clear() {
    items.clear();
  }

  public Optional<CartItem> findItem(String productId) {
    return items.stream().filter(item -> item.getProduct().getId().equals(productId)).findFirst();
  }

  private CartItem requireItem(String productId) {
    return findItem(productId)
        .orElseThrow(() -> new NotFoundException("The product is not in the cart."));
  }

  public Money totalAmount() {
    return items.stream().map(CartItem::subtotal).reduce(Money.ZERO, Money::plus);
  }

  public int totalQuantity() {
    return items.stream().mapToInt(item -> item.getQuantity().getValue()).sum();
  }

  public boolean isEmpty() {
    return items.isEmpty();
  }

  public boolean isOwnedBy(String userId) {
    return ownerId.equals(userId);
  }

  public String getId() {
    return id;
  }

  public String getOwnerId() {
    return ownerId;
  }

  public List<CartItem> getItems() {
    return Collections.unmodifiableList(items);
  }
}
