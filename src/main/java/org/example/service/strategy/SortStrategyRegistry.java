package org.example.service.strategy;

import org.example.model.entity.Product;
import org.example.model.enums.SortOption;
import org.example.model.exception.ValidationException;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.Map;

public class SortStrategyRegistry {
  private final Map<SortOption, ProductSortStrategy> strategies = new EnumMap<>(SortOption.class);

  public SortStrategyRegistry() {
    register(SortOption.CHEAPEST, () -> Comparator.comparing(Product::getPrice));
    register(SortOption.MOST_EXPENSIVE, () -> Comparator.comparing(Product::getPrice).reversed());
    register(SortOption.NEWEST, () -> Comparator.comparing(Product::getCreatedAt).reversed());
    register(SortOption.MOST_POPULAR,
        () -> Comparator.comparingInt(Product::getPurchaseCount).reversed());
    register(SortOption.HIGHEST_RATED,
        () -> Comparator.comparingDouble(Product::getAverageRating).reversed());
  }

  public void register(SortOption option, ProductSortStrategy strategy) {
    strategies.put(option, strategy);
  }

  public ProductSortStrategy resolve(SortOption option) {
    ProductSortStrategy strategy = strategies.get(option);
    if (strategy == null) {
      throw new ValidationException("Unsupported sort option: " + option);
    }
    return strategy;
  }
}
