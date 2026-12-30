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
import org.example.repository.OrderRepository;
import org.example.service.port.PurchaseVerifier;
import org.example.service.port.SessionReader;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class OrderService implements PurchaseVerifier {
  private final OrderRepository orderRepository;
  private final CartService cartService;
  private final SessionReader session;

  public OrderService(OrderRepository orderRepository, CartService cartService,
      SessionReader session) {
    this.orderRepository = orderRepository;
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
    return orderRepository.save(Order.createFrom(cart));
  }

  private void ensureItemsStillAvailable(Cart cart) {
    for (CartItem item : cart.getItems()) {
      requireAvailableForOrder(item.getProduct(), item.getQuantity().getValue());
    }
  }

  /**
   * Shared availability business rule used during both checkout and payment confirmation so the
   * check is defined in a single place.
   */
  static void requireAvailableForOrder(Product product, int requestedQuantity) {
    if (!product.isPurchasable() || !product.canSupply(requestedQuantity)) {
      throw new BusinessRuleException(
          "Product '" + product.getName()
              + "' is no longer available in the requested quantity.");
    }
  }

  public Order save(Order order) {
    return orderRepository.save(order);
  }

  public Order chooseShippingAddress(String orderId, String addressId) {
    User user = session.requireCustomer();
    Order order = getMyOrder(orderId);
    Address address = user.findAddress(addressId).orElseThrow(
        () -> new AccessDeniedException("The address must belong to the same user."));
    order.assignShippingAddress(address);
    return orderRepository.save(order);
  }

  public Money getFinalAmount(String orderId) {
    return getMyOrder(orderId).getTotalAmount();
  }

  public Order getMyOrder(String orderId) {
    User user = session.requireCustomer();
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new NotFoundException("The order does not exist."));
    if (!order.isOwnedBy(user.getId())) {
      throw new AccessDeniedException("The order must belong to the same user.");
    }
    return order;
  }

  public List<Order> listMyOrders() {
    User user = session.requireCustomer();
    return orderRepository.findByCustomerId(user.getId()).stream()
        .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
        .collect(Collectors.toList());
  }

  public Order getOrderAsAdmin(String orderId) {
    session.requireAdmin();
    return orderRepository.findById(orderId)
        .orElseThrow(() -> new NotFoundException("The order does not exist."));
  }

  public List<Order> listAllOrders(OrderStatus statusOrNull) {
    session.requireAdmin();
    if (statusOrNull == null) {
      return orderRepository.findAll();
    }
    return orderRepository.findByStatus(statusOrNull);
  }

  @Override
  public boolean hasPurchased(String userId, String productId) {
    return orderRepository.existsPaidOrderContainingProduct(userId, productId);
  }
}
