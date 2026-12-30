package org.example.repository;

import org.example.model.entity.Product;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Repository contract for persisting and querying store products.
 *
 * <p>Storage failures are signaled via {@link DataAccessException} so callers never confuse a
 * failed read/write with an empty catalog result.
 */
public interface ProductRepository {
  /**
   * Saves a new or updated product (including metadata, stock, active status, purchase count, and
   * rating aggregates).
   *
   * <p><b>Use case(s):</b> Startup catalog seeding, admin create/edit/deactivate product, stock
   * adjustment, order fulfillment, product rating.
   *
   * @param product non-null product entity keyed by {@link Product#getId()}
   * @return the saved product; subsequent queries observe the updated state
   * @throws DataAccessException if the product cannot be persisted
   */
  Product save(Product product);

  /**
   * Finds a product by its unique identifier (active or inactive).
   *
   * <p><b>Use case(s):</b> Product details, add to cart, checkout/payment stock check, inventory
   * adjustment, review/rating target check, admin edit/deactivate.
   *
   * @param productId unique identifier of the product
   * @return an {@link Optional} containing the product when found, or {@link Optional#empty()} when
   *     the lookup completes and no product matches {@code productId}
   * @throws DataAccessException if the lookup fails to complete
   */
  Optional<Product> findById(String productId);

  /**
   * Returns all products regardless of active status.
   *
   * <p><b>Use case(s):</b> Admin list all products and view inventory.
   *
   * @return an unmodifiable list of all products, or an empty list when the catalog is empty
   * @throws DataAccessException if the lookup fails to complete
   */
  List<Product> findAll();

  /**
   * Returns all currently active products.
   *
   * <p><b>Use case(s):</b> Browse active product catalog.
   *
   * @return an unmodifiable list of active products, or an empty list when none are active
   * @throws DataAccessException if the lookup fails to complete
   */
  List<Product> findActive();

  /**
   * Returns all currently active products belonging to the specified category.
   *
   * <p><b>Use case(s):</b> Browse products by category.
   *
   * @param categoryId identifier of the category
   * @return an unmodifiable list of active products in {@code categoryId}, or an empty list when
   *     none match
   * @throws DataAccessException if the lookup fails to complete
   */
  List<Product> findActiveByCategoryId(String categoryId);

  /**
   * Returns all products satisfying the supplied predicate criteria.
   *
   * <p><b>Use case(s):</b> Keyword search and multi-criteria product filtering.
   *
   * @param criteria non-null predicate evaluated by the repository implementation
   * @return an unmodifiable list of matching products, or an empty list when none match
   * @throws DataAccessException if the lookup fails to complete
   */
  List<Product> findMatching(Predicate<Product> criteria);
}
