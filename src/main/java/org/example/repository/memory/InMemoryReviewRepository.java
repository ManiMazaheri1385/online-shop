package org.example.repository.memory;

import org.example.model.entity.Review;
import org.example.repository.ReviewRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class InMemoryReviewRepository implements ReviewRepository {
  private final List<Review> reviews = new ArrayList<>();

  @Override
  public Review save(Review review) {
    Objects.requireNonNull(review, "review must not be null");
    reviews.add(review);
    return review;
  }

  @Override
  public List<Review> findByProductId(String productId) {
    return reviews.stream()
        .filter(review -> review.getProductId().equals(productId))
        .toList();
  }
}
