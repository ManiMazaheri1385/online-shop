package org.example.repository;

import org.example.model.entity.Rating;

import java.util.Optional;

public interface RatingRepository {
  Rating save(Rating rating);

  Optional<Rating> findByUserAndProduct(String userId, String productId);
}
