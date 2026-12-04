package org.example.cli;

import org.example.model.entity.Cart;
import org.example.model.entity.CartItem;
import org.example.model.entity.Order;
import org.example.model.value.OrderItem;

import java.util.List;

public class OrderView {
  private final ConsoleWriter writer;

  public OrderView(ConsoleWriter writer) {
    this.writer = writer;
  }

  public void showCart(Cart cart) {
    if (cart.isEmpty()) {
      writer.println("The cart is empty.");
      return;
    }
    for (CartItem item : cart.getItems()) {
      writer.println(String.format("%s | %s | quantity %s | %s",
          item.getProduct().getId(), item.getProduct().getName(),
          item.getQuantity(), item.subtotal()));
    }
    writer.println("Total: " + cart.totalAmount());
  }

  public void showOrders(List<Order> orders) {
    if (orders.isEmpty()) {
      writer.println("There are no orders.");
      return;
    }
    orders.forEach(order -> writer.println(String.format("%s | customer %s | %s | %s",
        order.getId(), order.getCustomerId(), order.getTotalAmount(),
        order.getStatus().getDisplayName())));
  }

  public void showOrderDetails(Order order) {
    writer.println("Order " + order.getId() + " - status: " + order.getStatus().getDisplayName());
    for (OrderItem item : order.getItems()) {
      writer.println(String.format("  %s × %s = %s",
          item.getProductName(), item.getQuantity(), item.subtotal()));
    }
    writer.println("Final amount: " + order.getTotalAmount());
    String address = order.hasShippingAddress()
        ? AccountView.formatAddress(order.getShippingAddress())
        : "not chosen";
    writer.println("Shipping address: " + address);
  }

  public void showAdminOrderDetails(Order order) {
    writer.println("Customer: " + order.getCustomerId());
    showOrderDetails(order);
    writer.println("Payment attempts: " + order.getPayments().size());
  }
}
