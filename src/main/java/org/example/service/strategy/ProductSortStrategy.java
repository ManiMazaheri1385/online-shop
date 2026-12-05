package org.example.service.strategy;

import org.example.model.entity.Product;

import java.util.Comparator;

@FunctionalInterface
public interface ProductSortStrategy {
  Comparator<Product> comparator();
}
