package org.example.service;

import org.example.model.entity.User;
import org.example.model.exception.AccessDeniedException;

import java.util.Optional;

public class SessionContext {
  private User currentUser;

  public void start(User user) {
    this.currentUser = user;
  }

  public void end() {
    this.currentUser = null;
  }

  public Optional<User> getCurrentUser() {
    return Optional.ofNullable(currentUser);
  }

  public User requireLoggedIn() {
    if (currentUser == null) {
      throw new AccessDeniedException("Please sign in first.");
    }
    return currentUser;
  }

  public User requireCustomer() {
    User user = requireLoggedIn();
    if (user.isAdmin()) {
      throw new AccessDeniedException("This operation is only for customers.");
    }
    return user;
  }

  public boolean isAdminSignedIn() {
    return currentUser != null && currentUser.isAdmin();
  }

  public User requireAdmin() {
    User user = requireLoggedIn();
    if (!user.isAdmin()) {
      throw new AccessDeniedException("Only an admin can perform this operation.");
    }
    return user;
  }
}
