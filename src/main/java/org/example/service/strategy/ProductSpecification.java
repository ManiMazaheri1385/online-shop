package org.example.service.strategy;

import org.example.model.entity.Product;

@FunctionalInterface
public interface ProductSpecification {
  boolean isSatisfiedBy(Product product);

  default ProductSpecification and(ProductSpecification other) {
    return product -> this.isSatisfiedBy(product) && other.isSatisfiedBy(product);
  }
}
