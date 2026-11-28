package org.example.model.entity;

import org.example.model.IdGenerator;
import org.example.model.enums.OrderStatus;
import org.example.model.exception.BusinessRuleException;
import org.example.model.value.Money;
import org.example.model.value.OrderItem;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {
  private final String id;
  private final String customerId;
  private final List<OrderItem> items;
  private final Money totalAmount;
  private final LocalDateTime createdAt;
  private final List<Payment> payments = new ArrayList<>();
  private Address shippingAddress;
  private OrderStatus status = OrderStatus.PENDING_PAYMENT;

  private Order(String customerId, List<OrderItem> items) {
    this.id = IdGenerator.next("ORD");
    this.customerId = customerId;
    this.items = items;
    this.totalAmount = items.stream().map(OrderItem::subtotal).reduce(Money.ZERO, Money::plus);
    this.createdAt = LocalDateTime.now();
  }

  public static Order createFrom(Cart cart) {
    if (cart.isEmpty()) {
      throw new BusinessRuleException("The cart must not be empty.");
    }
    List<OrderItem> lines = new ArrayList<>();
    for (CartItem item : cart.getItems()) {
      Product p = item.getProduct();
      // Store price and name at purchase time so future product edits never alter past orders.
      lines.add(new OrderItem(p.getId(), p.getName(), p.getPrice(), item.getQuantity()));
    }
    return new Order(cart.getOwnerId(), lines);
  }

  public void assignShippingAddress(Address address) {
    this.shippingAddress = address;
  }

  public boolean hasShippingAddress() {
    return shippingAddress != null;
  }

  public boolean isPaid() {
    return status == OrderStatus.PAID;
  }

  public void markPaid() {
    if (isPaid()) {
      throw new BusinessRuleException("This order is already paid.");
    }
    this.status = OrderStatus.PAID;
  }

  public void markPaymentFailed() {
    if (isPaid()) {
      throw new BusinessRuleException("A paid order cannot be marked as failed.");
    }
    this.status = OrderStatus.PAYMENT_FAILED;
  }

  public void addPayment(Payment payment) {
    payments.add(payment);
  }

  public boolean containsProduct(String productId) {
    return items.stream().anyMatch(item -> item.getProductId().equals(productId));
  }

  public boolean isOwnedBy(String userId) {
    return customerId.equals(userId);
  }

  public String getId() {
    return id;
  }

  public String getCustomerId() {
    return customerId;
  }

  public List<OrderItem> getItems() {
    return Collections.unmodifiableList(items);
  }

  public Money getTotalAmount() {
    return totalAmount;
  }

  public OrderStatus getStatus() {
    return status;
  }

  public Address getShippingAddress() {
    return shippingAddress;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public List<Payment> getPayments() {
    return Collections.unmodifiableList(payments);
  }
}
