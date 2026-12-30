package org.example.repository;

import org.example.model.entity.User;
import org.example.model.value.ContactIdentifier;

import java.util.Optional;

/**
 * Repository contract for persisting and retrieving user accounts (customers and admins).
 *
 * <p>Storage failures are signaled via {@link DataAccessException} rather than empty results.
 */
public interface UserRepository {
  /**
   * Saves a new or updated user account (including profile edits, shipping addresses, and password
   * resets).
   *
   * <p><b>Use case(s):</b> Startup seeding, sign up, edit profile, password recovery, add/edit/
   * delete shipping address.
   *
   * @param user non-null user entity keyed by {@link User#getId()}
   * @return the saved user; subsequent lookups observe the updated state
   * @throws DataAccessException if the user cannot be persisted
   */
  User save(User user);

  /**
   * Finds a user by unique identifier.
   *
   * <p><b>Use case(s):</b> Account lookup by id.
   *
   * @param userId unique identifier of the user
   * @return an {@link Optional} containing the user when found, or {@link Optional#empty()} when
   *     the lookup completes and no user matches {@code userId}
   * @throws DataAccessException if the lookup fails to complete
   */
  Optional<User> findById(String userId);

  /**
   * Finds a user by normalized email address or mobile number.
   *
   * <p><b>Use case(s):</b> Sign up uniqueness check, sign in, password recovery.
   *
   * @param identifier validated {@link ContactIdentifier} (email or Iranian mobile number)
   * @return an {@link Optional} containing the matching user when found, or
   *     {@link Optional#empty()} when the lookup completes and no account uses {@code identifier}
   * @throws DataAccessException if the lookup fails to complete
   */
  Optional<User> findByIdentifier(ContactIdentifier identifier);
}
