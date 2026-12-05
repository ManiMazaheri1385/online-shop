package org.example.repository;

import org.example.model.entity.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
  Order save(Order order);

  Optional<Order> findById(String orderId);

  List<Order> findAll();
}
