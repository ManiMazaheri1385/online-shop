package org.example.service.port;

import org.example.model.entity.User;

import java.util.Optional;

public interface SessionReader {
  Optional<User> getCurrentUser();

  User requireLoggedIn();

  User requireCustomer();

  boolean isAdminSignedIn();

  User requireAdmin();
}
