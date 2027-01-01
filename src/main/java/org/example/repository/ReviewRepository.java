package org.example.repository;

import org.example.model.entity.Review;

import java.util.List;

/**
 * Repository contract for persisting and retrieving product text reviews.
 *
 * <p>Storage failures are signaled via {@link DataAccessException} rather than an empty list.
 */
public interface ReviewRepository {
  /**
   * Saves a new text review for a product.
   *
   * <p><b>Use case(s):</b> Add text review for a purchased product.
   *
   * @param review non-null review entity
   * @return the saved review; subsequent queries for its product id include this review
   * @throws DataAccessException if the review cannot be persisted
   */
  Review save(Review review);

  /**
   * Returns all reviews attached to the given product.
   *
   * <p><b>Use case(s):</b> View product details and customer reviews.
   *
   * @param productId identifier of the product
   * @return an unmodifiable list of reviews for {@code productId}, or an empty list when the
   *     product has no reviews yet
   * @throws DataAccessException if the lookup fails to complete
   */
  List<Review> findByProductId(String productId);
}
