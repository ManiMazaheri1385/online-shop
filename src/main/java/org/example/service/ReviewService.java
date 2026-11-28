package org.example.service;

import org.example.model.entity.Product;
import org.example.model.entity.Rating;
import org.example.model.entity.Review;
import org.example.model.entity.User;
import org.example.model.exception.BusinessRuleException;
import org.example.model.value.RatingScore;
import org.example.model.value.ReviewText;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReviewService {
  private final List<Review> reviews = new ArrayList<>();
  private final Map<String, Rating> ratingsByUserAndProduct = new HashMap<>();
  private final ProductService productService;
  private final OrderService orderService;
  private final SessionContext session;

  public ReviewService(
      ProductService productService, OrderService orderService, SessionContext session) {
    this.productService = productService;
    this.orderService = orderService;
    this.session = session;
  }

  public void checkCanReview(String productId) {
    User user = session.requireCustomer();
    Product product = productService.requireById(productId);
    requirePurchase(user, product);
  }

  public Review addReview(String productId, String rawText) {
    User user = session.requireCustomer();
    Product product = productService.requireById(productId);
    requirePurchase(user, product);
    Review review =
        new Review(productId, user.getId(), user.getDisplayName(), ReviewText.of(rawText));
    reviews.add(review);
    return review;
  }

  public Rating rateProduct(String productId, int rawScore) {
    User user = session.requireCustomer();
    Product product = productService.requireById(productId);
    requirePurchase(user, product);
    RatingScore score = RatingScore.of(rawScore);
    // Each customer may rate a product only once. A second rating updates their existing score.
    String key = user.getId() + "|" + productId;
    Rating existing = ratingsByUserAndProduct.get(key);
    if (existing == null) {
      Rating created = new Rating(productId, user.getId(), score);
      ratingsByUserAndProduct.put(key, created);
      product.addRating(score.getValue());
      return created;
    }
    product.replaceRating(existing.getScore().getValue(), score.getValue());
    existing.changeScore(score);
    return existing;
  }

  public List<Review> listReviews(String productId) {
    productService.requireById(productId);
    return reviews.stream()
        .filter(review -> review.getProductId().equals(productId))
        .collect(Collectors.toList());
  }

  private void requirePurchase(User user, Product product) {
    if (!orderService.hasPurchased(user.getId(), product.getId())) {
      throw new BusinessRuleException("The user must have bought the product.");
    }
  }
}
