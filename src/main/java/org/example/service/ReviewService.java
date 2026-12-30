package org.example.service;

import org.example.model.entity.Product;
import org.example.model.entity.Rating;
import org.example.model.entity.Review;
import org.example.model.entity.User;
import org.example.model.exception.BusinessRuleException;
import org.example.model.value.RatingScore;
import org.example.model.value.ReviewText;
import org.example.repository.ProductRepository;
import org.example.repository.RatingRepository;
import org.example.repository.ReviewRepository;
import org.example.service.port.ProductCatalogReader;
import org.example.service.port.PurchaseVerifier;
import org.example.service.port.SessionReader;

import java.util.List;
import java.util.Optional;

public class ReviewService {
  private final ReviewRepository reviewRepository;
  private final RatingRepository ratingRepository;
  private final ProductCatalogReader productCatalog;
  private final ProductRepository productRepository;
  private final PurchaseVerifier purchaseVerifier;
  private final SessionReader session;

  public ReviewService(ReviewRepository reviewRepository, RatingRepository ratingRepository,
      ProductCatalogReader productCatalog, ProductRepository productRepository,
      PurchaseVerifier purchaseVerifier, SessionReader session) {
    this.reviewRepository = reviewRepository;
    this.ratingRepository = ratingRepository;
    this.productCatalog = productCatalog;
    this.productRepository = productRepository;
    this.purchaseVerifier = purchaseVerifier;
    this.session = session;
  }

  public void checkCanReview(String productId) {
    User user = session.requireCustomer();
    Product product = productCatalog.requireById(productId);
    requirePurchase(user, product);
  }

  public Review addReview(String productId, String rawText) {
    User user = session.requireCustomer();
    Product product = productCatalog.requireById(productId);
    requirePurchase(user, product);
    Review review =
        new Review(productId, user.getId(), user.getDisplayName(), ReviewText.of(rawText));
    return reviewRepository.save(review);
  }

  public Rating rateProduct(String productId, int rawScore) {
    User user = session.requireCustomer();
    Product product = productCatalog.requireById(productId);
    requirePurchase(user, product);
    RatingScore score = RatingScore.of(rawScore);
    Optional<Rating> existing = ratingRepository.findByUserAndProduct(user.getId(), productId);
    if (existing.isEmpty()) {
      Rating created = new Rating(productId, user.getId(), score);
      product.addRating(score.getValue());
      productRepository.save(product);
      return ratingRepository.save(created);
    }
    Rating rating = existing.get();
    product.replaceRating(rating.getScore().getValue(), score.getValue());
    productRepository.save(product);
    rating.changeScore(score);
    return ratingRepository.save(rating);
  }

  public List<Review> listReviews(String productId) {
    productCatalog.requireById(productId);
    return reviewRepository.findByProductId(productId);
  }

  private void requirePurchase(User user, Product product) {
    if (!purchaseVerifier.hasPurchased(user.getId(), product.getId())) {
      throw new BusinessRuleException("The user must have bought the product.");
    }
  }
}
