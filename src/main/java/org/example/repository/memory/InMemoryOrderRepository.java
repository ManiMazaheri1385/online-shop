package org.example.repository.memory;

import org.example.model.entity.Order;
import org.example.repository.OrderRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryOrderRepository implements OrderRepository {
  private final Map<String, Order> orders = new LinkedHashMap<>();

  @Override
  public Order save(Order order) {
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
}
