package org.example.repository;

import org.example.model.entity.Category;

import java.util.List;
import java.util.Optional;

/**
 * Repository contract for persisting and querying product categories.
 *
 * <p>Only operations required by active use cases are exposed. Storage failures are signaled via
 * {@link DataAccessException} rather than empty results.
 */
public interface CategoryRepository {
  /**
   * Saves a new or updated category.
   *
   * <p><b>Use case(s):</b> Startup catalog seeding, admin category creation.
   *
   * @param category non-null category entity keyed by {@link Category#getId()}
   * @return the saved category; subsequent calls to {@link #findById(String)} observe its state
   * @throws DataAccessException if the category cannot be persisted
   */
  Category save(Category category);

  /**
   * Finds a category by its unique identifier (active or inactive).
   *
   * <p><b>Use case(s):</b> Browse by category, filter by category, admin create/edit product.
   *
   * @param categoryId unique identifier of the category
   * @return an {@link Optional} containing the category when found, or {@link Optional#empty()}
   *     when the lookup completes and no category matches {@code categoryId}
   * @throws DataAccessException if the lookup fails to complete
   */
  Optional<Category> findById(String categoryId);

  /**
   * Returns all currently active categories.
   *
   * <p><b>Use case(s):</b> View categories, browse products by category, filter by category,
   * catalog display.
   *
   * @return an unmodifiable list of active categories, or an empty list when none are active
   * @throws DataAccessException if the lookup fails to complete
   */
  List<Category> findActive();
}
