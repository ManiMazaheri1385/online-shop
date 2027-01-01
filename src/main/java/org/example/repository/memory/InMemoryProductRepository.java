package org.example.repository.memory;

import org.example.model.entity.Product;
import org.example.repository.ProductRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

public class InMemoryProductRepository implements ProductRepository {
  private final Map<String, Product> products = new LinkedHashMap<>();

  @Override
  public Product save(Product product) {
    Objects.requireNonNull(product, "product must not be null");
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

  @Override
  public List<Product> findActive() {
    return products.values().stream()
        .filter(Product::isActive)
        .toList();
  }

  @Override
  public List<Product> findActiveByCategoryId(String categoryId) {
    return products.values().stream()
        .filter(Product::isActive)
        .filter(product -> product.getCategoryId().equals(categoryId))
        .toList();
  }

  @Override
  public List<Product> findMatching(Predicate<Product> criteria) {
    Objects.requireNonNull(criteria, "criteria must not be null");
    return products.values().stream()
        .filter(criteria)
        .toList();
  }
}
