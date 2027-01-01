package org.example.repository;

import org.example.model.entity.Cart;

import java.util.Optional;

/**
 * Repository contract for persisting and retrieving customer shopping carts.
 *
 * <p>Storage failures are always signaled via {@link DataAccessException} and must never be
 * disguised as an empty {@link Optional}.
 */
public interface CartRepository {
  /**
   * Saves a new or updated cart for its owner.
   *
   * <p><b>Use case(s):</b> Add to cart, view cart (lazy creation), change item quantity, remove
   * item from cart, clear cart after successful payment.
   *
   * @param cart non-null cart keyed by {@link Cart#getOwnerId()}
   * @return the saved cart; subsequent lookups by owner id return this cart state
   * @throws DataAccessException if the cart cannot be persisted
   */
  Cart save(Cart cart);

  /**
   * Finds the cart belonging to the given customer.
   *
   * <p><b>Use case(s):</b> Add to cart, view cart, change item quantity, remove item from cart,
   * clear cart, start checkout.
   *
   * @param ownerId identifier of the customer who owns the cart
   * @return an {@link Optional} containing the cart when found, or {@link Optional#empty()} when
   *     the lookup completes and the customer does not yet have a cart
   * @throws DataAccessException if the lookup fails to complete
   */
  Optional<Cart> findByOwnerId(String ownerId);
}
