package org.example.model.value;

import org.example.model.exception.ValidationException;

public final class ProductFilter {
  private final String categoryId;
  private final Money minPrice;
  private final Money maxPrice;
  private final String brand;
  private final Integer minRating;
  private final Integer maxRating;
  private final boolean inStockOnly;

  public ProductFilter(String categoryId, Money minPrice, Money maxPrice, String brand,
      Integer minRating, Integer maxRating, boolean inStockOnly) {
    validatePriceRange(minPrice, maxPrice);
    validateRatingRange(minRating, maxRating);
    this.categoryId = categoryId;
    this.minPrice = minPrice;
    this.maxPrice = maxPrice;
    this.brand = brand;
    this.minRating = minRating;
    this.maxRating = maxRating;
    this.inStockOnly = inStockOnly;
  }

  public static void validatePriceRange(Money min, Money max) {
    if (min != null && max != null && min.compareTo(max) > 0) {
      throw new ValidationException(
          "The minimum price must not be greater than the maximum price.");
    }
  }

  public static void validateRatingRange(Integer min, Integer max) {
    if (min != null) {
      RatingScore.of(min);
    }
    if (max != null) {
      RatingScore.of(max);
    }
    if (min != null && max != null && min > max) {
      throw new ValidationException(
          "The minimum rating must not be greater than the maximum rating.");
    }
  }

  public String getCategoryId() {
    return categoryId;
  }

  public Money getMinPrice() {
    return minPrice;
  }

  public Money getMaxPrice() {
    return maxPrice;
  }

  public String getBrand() {
    return brand;
  }

  public Integer getMinRating() {
    return minRating;
  }

  public Integer getMaxRating() {
    return maxRating;
  }

  public boolean isInStockOnly() {
    return inStockOnly;
  }
}
