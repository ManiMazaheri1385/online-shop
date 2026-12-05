package org.example.service;

import org.example.model.entity.User;
import org.example.model.exception.AccessDeniedException;
import org.example.service.port.SessionManager;

import java.util.Optional;

public class SessionContext implements SessionManager {
  private User currentUser;

  @Override
  public void start(User user) {
    this.currentUser = user;
  }

  @Override
  public void end() {
    this.currentUser = null;
  }

  @Override
  public Optional<User> getCurrentUser() {
    return Optional.ofNullable(currentUser);
  }

  @Override
  public User requireLoggedIn() {
    if (currentUser == null) {
      throw new AccessDeniedException("Please sign in first.");
    }
    return currentUser;
  }

  @Override
  public User requireCustomer() {
    User user = requireLoggedIn();
    if (user.isAdmin()) {
      throw new AccessDeniedException("This operation is only for customers.");
    }
    return user;
  }

  @Override
  public boolean isAdminSignedIn() {
    return currentUser != null && currentUser.isAdmin();
  }

  @Override
  public User requireAdmin() {
    User user = requireLoggedIn();
    if (!user.isAdmin()) {
      throw new AccessDeniedException("Only an admin can perform this operation.");
    }
    return user;
  }
}
