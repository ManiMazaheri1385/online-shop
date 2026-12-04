package org.example.cli;

import org.example.model.entity.Category;
import org.example.model.entity.Product;
import org.example.model.entity.Review;
import org.example.service.port.CategoryReader;

import java.util.List;

public class CatalogView {
  private final ConsoleWriter writer;
  private final CategoryReader categoryReader;

  public CatalogView(ConsoleWriter writer, CategoryReader categoryReader) {
    this.writer = writer;
    this.categoryReader = categoryReader;
  }

  public void showProducts(List<Product> products) {
    if (products.isEmpty()) {
      writer.println("No products found.");
      return;
    }
    for (Product p : products) {
      writer.println(String.format("%s | %s | %s | %s | rating %.1f",
          p.getId(), p.getName(), p.getPrice(), stockText(p), p.getAverageRating()));
    }
  }

  private static String stockText(Product product) {
    return product.isInStock() ? "stock " + product.getStock() : "out of stock";
  }

  public void showProductDetails(Product p, List<Review> reviews) {
    writer.println("Name: " + p.getName() + (p.isActive() ? "" : "  (inactive - cannot be bought)"));
    writer.println("Description: " + p.getDescription());
    writer.println("Brand: " + p.getBrand());
    writer.println("Price: " + p.getPrice());
    writer.println("Stock: " + p.getStock());
    writer.println("Category: " + categoryReader.requireById(p.getCategoryId()).getName());
    writer.println(String.format("Rating: %.1f (%d votes)", p.getAverageRating(), p.getRatingCount()));
    String images = p.getImageUrls().isEmpty() ? "-" : String.join(", ", p.getImageUrls());
    writer.println("Images: " + images);
    showReviews(reviews);
  }

  public void showReviews(List<Review> reviews) {
    if (reviews.isEmpty()) {
      writer.println("There are no reviews yet.");
      return;
    }
    writer.println("Customer reviews:");
    for (Review r : reviews) {
      writer.println("  - " + r.getPublicAuthorName() + ": " + r.getText().getValue());
    }
  }

  public void showCategories(List<Category> categories) {
    if (categories.isEmpty()) {
      writer.println("There are no active categories.");
      return;
    }
    categories.forEach(category -> writer.println(category.getId() + " | " + category.getName()));
  }

  public void showInventory(List<Product> products) {
    products.forEach(product -> writer.println(String.format("%s | %s | stock %d%s",
        product.getId(), product.getName(), product.getStock(),
        product.isActive() ? "" : " | inactive")));
  }
}
