package org.example.repository.memory;

import org.example.model.entity.Cart;
import org.example.repository.CartRepository;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryCartRepository implements CartRepository {
  private final Map<String, Cart> cartsByOwner = new LinkedHashMap<>();

  @Override
  public Cart save(Cart cart) {
    cartsByOwner.put(cart.getOwnerId(), cart);
    return cart;
  }

  @Override
  public Optional<Cart> findByOwnerId(String ownerId) {
    return Optional.ofNullable(cartsByOwner.get(ownerId));
  }
}
