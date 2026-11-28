package org.example.service;

import org.example.model.entity.Address;
import org.example.model.entity.Cart;
import org.example.model.entity.CartItem;
import org.example.model.entity.Order;
import org.example.model.entity.Product;
import org.example.model.entity.User;
import org.example.model.enums.OrderStatus;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.NotFoundException;
import org.example.model.value.Money;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class OrderService {
  private final Map<String, Order> orders = new LinkedHashMap<>();
  private final CartService cartService;
  private final SessionContext session;

  public OrderService(CartService cartService, SessionContext session) {
    this.cartService = cartService;
    this.session = session;
  }

  public Order startCheckout() {
    User user = session.requireCustomer();
    Cart cart = cartService.viewCart();
    if (cart.isEmpty()) {
      throw new BusinessRuleException("The cart is empty, so no order can be placed.");
    }
    if (user.getAddresses().isEmpty()) {
      throw new BusinessRuleException("Add a shipping address in your profile first.");
    }
    ensureItemsStillAvailable(cart);
    Order order = Order.createFrom(cart);
    orders.put(order.getId(), order);
    return order;
  }

  private void ensureItemsStillAvailable(Cart cart) {
    for (CartItem item : cart.getItems()) {
      Product product = item.getProduct();
      if (!product.isPurchasable() || !product.canSupply(item.getQuantity().getValue())) {
        throw new BusinessRuleException(
            "Product '" + product.getName()
                + "' is no longer available in the requested quantity.");
      }
    }
  }

  public Order chooseShippingAddress(String orderId, String addressId) {
    User user = session.requireCustomer();
    Order order = getMyOrder(orderId);
    Address address = user.findAddress(addressId).orElseThrow(
        () -> new AccessDeniedException("The address must belong to the same user."));
    order.assignShippingAddress(address);
    return order;
  }

  public Money getFinalAmount(String orderId) {
    return getMyOrder(orderId).getTotalAmount();
  }

  public Order getMyOrder(String orderId) {
    User user = session.requireCustomer();
    Order order = orders.get(orderId);
    if (order == null) {
      throw new NotFoundException("The order does not exist.");
    }
    if (!order.isOwnedBy(user.getId())) {
      throw new AccessDeniedException("The order must belong to the same user.");
    }
    return order;
  }

  public List<Order> listMyOrders() {
    User user = session.requireCustomer();
    return orders.values().stream()
        .filter(order -> order.isOwnedBy(user.getId()))
        .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
        .collect(Collectors.toList());
  }

  public Order getOrderAsAdmin(String orderId) {
    session.requireAdmin();
    Order order = orders.get(orderId);
    if (order == null) {
      throw new NotFoundException("The order does not exist.");
    }
    return order;
  }

  public List<Order> listAllOrders(OrderStatus statusOrNull) {
    session.requireAdmin();
    return orders.values().stream()
        .filter(order -> statusOrNull == null || order.getStatus() == statusOrNull)
        .collect(Collectors.toList());
  }

  public boolean hasPurchased(String userId, String productId) {
    return orders.values().stream()
        .anyMatch(order -> order.isOwnedBy(userId) && order.isPaid()
            && order.containsProduct(productId));
  }
}
