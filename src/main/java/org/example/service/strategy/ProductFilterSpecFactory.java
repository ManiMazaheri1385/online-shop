package org.example.service.strategy;

import org.example.model.entity.Product;
import org.example.model.value.Money;
import org.example.model.value.ProductFilter;

public class ProductFilterSpecFactory {
  public ProductSpecification fromFilter(ProductFilter filter) {
    ProductSpecification spec = Product::isActive;
    if (filter.getCategoryId() != null) {
      spec = spec.and(p -> filter.getCategoryId().equals(p.getCategoryId()));
    }
    if (filter.getMinPrice() != null || filter.getMaxPrice() != null) {
      spec = spec.and(p -> matchesPrice(p, filter.getMinPrice(), filter.getMaxPrice()));
    }
    if (filter.getBrand() != null) {
      spec = spec.and(p -> filter.getBrand().equalsIgnoreCase(p.getBrand()));
    }
    if (filter.getMinRating() != null || filter.getMaxRating() != null) {
      spec = spec.and(p -> matchesRating(p, filter.getMinRating(), filter.getMaxRating()));
    }
    if (filter.isInStockOnly()) {
      spec = spec.and(Product::isInStock);
    }
    return spec;
  }

  private static boolean matchesPrice(Product product, Money min, Money max) {
    Money price = product.getPrice();
    return (min == null || price.compareTo(min) >= 0)
        && (max == null || price.compareTo(max) <= 0);
  }

  private static boolean matchesRating(Product product, Integer min, Integer max) {
    double average = product.getAverageRating();
    return (min == null || average >= min) && (max == null || average <= max);
  }
}
