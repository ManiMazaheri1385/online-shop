package org.example.repository;

import org.example.model.entity.StockChange;

import java.util.List;

/**
 * Repository contract for recording and retrieving inventory audit history entries.
 *
 * <p>Storage failures are signaled via {@link DataAccessException} rather than an empty list.
 */
public interface StockChangeRepository {
  /**
   * Appends a new stock-change audit record.
   *
   * <p><b>Use case(s):</b> Admin manual stock adjustment, automatic stock deduction on order
   * fulfillment.
   *
   * @param record non-null {@link StockChange} entry
   * @return the saved audit record; subsequent calls to {@link #findByProductId(String)} observe
   *     this entry
   * @throws DataAccessException if the record cannot be persisted
   */
  StockChange save(StockChange record);

  /**
   * Returns all recorded stock changes for the given product.
   *
   * <p><b>Use case(s):</b> Admin inspect stock-change history of a product.
   *
   * @param productId identifier of the product
   * @return an unmodifiable list of audit entries for {@code productId}, or an empty list when no
   *     changes have been recorded
   * @throws DataAccessException if the lookup fails to complete
   */
  List<StockChange> findByProductId(String productId);
}
