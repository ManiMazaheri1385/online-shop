package org.example.repository.memory;

import org.example.model.entity.Order;
import org.example.model.enums.OrderStatus;
import org.example.repository.OrderRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class InMemoryOrderRepository implements OrderRepository {
  private final Map<String, Order> orders = new LinkedHashMap<>();

  @Override
  public Order save(Order order) {
    Objects.requireNonNull(order, "order must not be null");
    orders.put(order.getId(), order);
    return order;
  }

  @Override
  public Optional<Order> findById(String orderId) {
    return Optional.ofNullable(orders.get(orderId));
  }

  @Override
  public List<Order> findAll() {
    return List.copyOf(orders.values());
  }

  @Override
  public List<Order> findByCustomerId(String customerId) {
    return orders.values().stream()
        .filter(order -> order.isOwnedBy(customerId))
        .toList();
  }

  @Override
  public List<Order> findByStatus(OrderStatus status) {
    Objects.requireNonNull(status, "status must not be null");
    return orders.values().stream()
        .filter(order -> order.getStatus() == status)
        .toList();
  }

  @Override
  public boolean existsPaidOrderContainingProduct(String customerId, String productId) {
    return orders.values().stream()
        .anyMatch(order -> order.isOwnedBy(customerId)
            && order.isPaid()
            && order.containsProduct(productId));
  }
}
