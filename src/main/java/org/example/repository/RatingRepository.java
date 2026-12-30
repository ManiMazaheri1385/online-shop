package org.example.repository;

import org.example.model.entity.Rating;

import java.util.Optional;

/**
 * Repository contract for persisting and retrieving customer product ratings.
 *
 * <p>Storage failures are signaled via {@link DataAccessException} and remain strictly distinct
 * from an empty {@link Optional}.
 */
public interface RatingRepository {
  /**
   * Saves a new or updated rating keyed by user and product.
   *
   * <p><b>Use case(s):</b> Submit product rating, update existing product rating.
   *
   * @param rating non-null rating entity containing user id, product id, and score
   * @return the saved rating; subsequent lookups observe the updated score
   * @throws DataAccessException if the rating cannot be persisted
   */
  Rating save(Rating rating);

  /**
   * Finds the existing rating submitted by a user for a specific product.
   *
   * <p><b>Use case(s):</b> Submit or update product rating (prevents duplicate rating counts).
   *
   * @param userId identifier of the customer
   * @param productId identifier of the product
   * @return an {@link Optional} containing the rating when found, or {@link Optional#empty()} when
   *     the lookup completes and the user has not yet rated the product
   * @throws DataAccessException if the lookup fails to complete
   */
  Optional<Rating> findByUserAndProduct(String userId, String productId);
}
