package org.example.repository.memory;

import org.example.model.entity.Rating;
import org.example.repository.RatingRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryRatingRepository implements RatingRepository {
  private final Map<String, Rating> ratingsByUserAndProduct = new HashMap<>();

  @Override
  public Rating save(Rating rating) {
    ratingsByUserAndProduct.put(key(rating.getUserId(), rating.getProductId()), rating);
    return rating;
  }

  @Override
  public Optional<Rating> findByUserAndProduct(String userId, String productId) {
    return Optional.ofNullable(ratingsByUserAndProduct.get(key(userId, productId)));
  }

  private static String key(String userId, String productId) {
    return userId + "|" + productId;
  }
}
