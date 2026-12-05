package org.example.repository;

import org.example.model.entity.Cart;

import java.util.Optional;

public interface CartRepository {
  Cart save(Cart cart);

  Optional<Cart> findByOwnerId(String ownerId);
}
