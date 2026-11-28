package org.example.model.entity;

import org.example.model.IdGenerator;
import org.example.model.Preconditions;
import org.example.model.exception.ValidationException;
import org.example.model.value.Money;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Product {
  private final String id;
  private final LocalDateTime createdAt;
  private final List<String> imageUrls;
  private String name;
  private String description;
  private String brand;
  private Money price;
  private int stock;
  private String categoryId;
  private boolean active = true;
  private int purchaseCount;
  private int ratingSum;
  private int ratingCount;

  public Product(String name, String description, String brand, Money price,
      int stock, String categoryId, List<String> imageUrls) {
    this.id = IdGenerator.next("PRD");
    this.createdAt = LocalDateTime.now();
    this.imageUrls = new ArrayList<>(imageUrls);
    applyDetails(name, description, brand, price, stock, categoryId);
  }

  public void updateDetails(String name, String description, String brand, Money price,
      int stock, String categoryId) {
    applyDetails(name, description, brand, price, stock, categoryId);
  }

  public static String requireName(String name) {
    return Preconditions.requireText(name, "Product name must not be blank.");
  }

  public static int requireStock(int stock) {
    if (stock < 0) {
      throw new ValidationException("Stock must not be negative.");
    }
    return stock;
  }

  private void applyDetails(String name, String description, String brand, Money price,
      int stock, String categoryId) {
    String validName = requireName(name);
    String validCategoryId =
        Preconditions.requireText(categoryId, "A product must have a category.");
    if (price == null) {
      throw new ValidationException("Product price must not be empty.");
    }
    requireStock(stock);
    this.name = validName;
    this.categoryId = validCategoryId;
    this.description = description == null ? "" : description.trim();
    this.brand = brand == null ? "" : brand.trim();
    this.price = price;
    this.stock = stock;
  }

  public void changeStock(int delta) {
    int updated = this.stock + delta;
    if (updated < 0) {
      throw new ValidationException("Stock cannot become negative.");
    }
    this.stock = updated;
  }

  public void deactivate() {
    this.active = false;
  }

  public boolean isPurchasable() {
    return active && stock > 0;
  }

  public boolean isInStock() {
    return stock > 0;
  }

  public boolean canSupply(int quantity) {
    return this.stock >= quantity;
  }

  public void recordPurchase(int quantity) {
    this.purchaseCount += quantity;
  }

  public void addRating(int score) {
    ratingSum += score;
    ratingCount++;
  }

  public void replaceRating(int oldScore, int newScore) {
    // User is updating an existing vote, so total score changes but vote count stays the same.
    ratingSum = ratingSum - oldScore + newScore;
  }

  public double getAverageRating() {
    return ratingCount == 0 ? 0.0 : (double) ratingSum / ratingCount;
  }

  public String getId() {
    return id;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public List<String> getImageUrls() {
    return List.copyOf(imageUrls);
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

  public String getBrand() {
    return brand;
  }

  public Money getPrice() {
    return price;
  }

  public int getStock() {
    return stock;
  }

  public String getCategoryId() {
    return categoryId;
  }

  public boolean isActive() {
    return active;
  }

  public int getPurchaseCount() {
    return purchaseCount;
  }

  public int getRatingCount() {
    return ratingCount;
  }
}
