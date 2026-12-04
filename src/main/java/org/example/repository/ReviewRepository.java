package org.example.repository;

import org.example.model.entity.Review;

import java.util.List;

public interface ReviewRepository {
  Review save(Review review);

  List<Review> findByProductId(String productId);
}
