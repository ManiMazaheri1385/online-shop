package org.example.repository;

/**
 * Repository contract for tracking confirmed payment transaction identifiers to enforce payment
 * idempotency.
 *
 * <p>Storage failures are signaled via {@link DataAccessException} so callers never mistake a
 * failed duplicate check for a non-duplicate transaction.
 */
public interface TransactionRepository {
  /**
   * Checks whether a successful payment transaction identifier has already been recorded.
   *
   * <p><b>Use case(s):</b> Confirm payment (prevents duplicate settlement/stock deduction).
   *
   * @param transactionId transaction identifier returned by the payment gateway
   * @return {@code true} if {@code transactionId} was already recorded; {@code false} when the
   *     check completes and the identifier has not been recorded yet
   * @throws DataAccessException if the check fails to complete
   */
  boolean contains(String transactionId);

  /**
   * Records a successful payment transaction identifier.
   *
   * <p><b>Use case(s):</b> Confirm payment after all guards succeed.
   *
   * @param transactionId non-null transaction identifier to record
   * @throws DataAccessException if the identifier cannot be persisted
   */
  void record(String transactionId);
}
