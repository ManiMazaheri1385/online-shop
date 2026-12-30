package org.example.repository;

/**
 * Unchecked exception signaling that a repository read or write operation failed to complete
 * because of an underlying storage or data-access problem.
 *
 * <p>Throwing this exception keeps data-access failures strictly distinct from valid empty query
 * results such as {@code Optional.empty()}, an empty {@code List}, or {@code false}.
 */
public class DataAccessException extends RuntimeException {
  public DataAccessException(String message) {
    super(message);
  }

  public DataAccessException(String message, Throwable cause) {
    super(message, cause);
  }
}
