package org.example.repository.memory;

import org.example.model.entity.User;
import org.example.model.value.ContactIdentifier;
import org.example.repository.UserRepository;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryUserRepository implements UserRepository {
  private final Map<String, User> usersById = new LinkedHashMap<>();

  @Override
  public User save(User user) {
    usersById.put(user.getId(), user);
    return user;
  }

  @Override
  public Optional<User> findById(String userId) {
    return Optional.ofNullable(usersById.get(userId));
  }

  @Override
  public Optional<User> findByIdentifier(ContactIdentifier identifier) {
    return usersById.values().stream()
        .filter(user -> user.matches(identifier))
        .findFirst();
  }
}
