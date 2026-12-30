package org.example.repository;

import org.example.model.entity.Order;
import org.example.model.enums.OrderStatus;

import java.util.List;
import java.util.Optional;

/**
 * Repository contract for persisting and querying customer orders.
 *
 * <p>Query filtering is encapsulated inside the repository so services do not scan full datasets
 * for customer-specific, status-specific, or verified-purchase checks. Storage failures throw
 * {@link DataAccessException}.
 */
public interface OrderRepository {
  /**
   * Saves a new or updated order (including address assignment, payment attempts, and paid/failed
   * status transitions).
   *
   * <p><b>Use case(s):</b> Checkout, choose shipping address, pay order, confirm/reject payment.
   *
   * @param order non-null order entity keyed by {@link Order#getId()}
   * @return the saved order; subsequent lookups observe the updated state
   * @throws DataAccessException if the order cannot be persisted
   */
  Order save(Order order);

  /**
   * Finds an order by its unique identifier.
   *
   * <p><b>Use case(s):</b> View order details (customer/admin), choose shipping address, view final
   * order amount, pay order.
   *
   * @param orderId unique identifier of the order
   * @return an {@link Optional} containing the order when found, or {@link Optional#empty()} when
   *     the lookup completes and no order matches {@code orderId}
   * @throws DataAccessException if the lookup fails to complete
   */
  Optional<Order> findById(String orderId);

  /**
   * Returns all orders stored in the system.
   *
   * <p><b>Use case(s):</b> Admin list all orders without a status filter.
   *
   * @return an unmodifiable list of all orders, or an empty list when no orders exist
   * @throws DataAccessException if the lookup fails to complete
   */
  List<Order> findAll();

  /**
   * Returns all orders owned by the specified customer.
   *
   * <p><b>Use case(s):</b> Customer view order history.
   *
   * @param customerId identifier of the customer
   * @return an unmodifiable list of matching orders, or an empty list when the customer has no
   *     orders
   * @throws DataAccessException if the lookup fails to complete
   */
  List<Order> findByCustomerId(String customerId);

  /**
   * Returns all orders currently in the given lifecycle status.
   *
   * <p><b>Use case(s):</b> Admin filter all orders by status.
   *
   * @param status non-null target {@link OrderStatus}
   * @return an unmodifiable list of orders in {@code status}, or an empty list when none match
   * @throws DataAccessException if the lookup fails to complete
   */
  List<Order> findByStatus(OrderStatus status);

  /**
   * Checks whether the specified customer has at least one paid order containing the given product.
   *
   * <p><b>Use case(s):</b> Add text review, submit or update product rating (verified-purchase
   * rule).
   *
   * @param customerId identifier of the customer
   * @param productId identifier of the product
   * @return {@code true} if a paid order owned by {@code customerId} contains {@code productId};
   *     {@code false} when the check completes and no such order exists
   * @throws DataAccessException if the lookup fails to complete
   */
  boolean existsPaidOrderContainingProduct(String customerId, String productId);
}
