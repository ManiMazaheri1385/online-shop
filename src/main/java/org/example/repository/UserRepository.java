package org.example.repository;

import org.example.model.entity.User;
import org.example.model.value.ContactIdentifier;

import java.util.Optional;

public interface UserRepository {
  User save(User user);

  Optional<User> findById(String userId);

  Optional<User> findByIdentifier(ContactIdentifier identifier);
}
