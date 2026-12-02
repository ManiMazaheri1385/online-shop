package org.example.repository.memory;

import org.example.model.entity.Product;
import org.example.repository.ProductRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryProductRepository implements ProductRepository {
  private final Map<String, Product> products = new LinkedHashMap<>();

  @Override
  public Product save(Product product) {
    products.put(product.getId(), product);
    return product;
  }

  @Override
  public Optional<Product> findById(String productId) {
    return Optional.ofNullable(products.get(productId));
  }

  @Override
  public List<Product> findAll() {
    return List.copyOf(products.values());
  }
}
