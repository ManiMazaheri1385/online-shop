package org.example.repository;

import org.example.model.entity.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
  Product save(Product product);

  Optional<Product> findById(String productId);

  List<Product> findAll();
}
