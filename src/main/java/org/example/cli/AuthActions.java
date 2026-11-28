package org.example.cli;

import org.example.model.Preconditions;
import org.example.model.entity.User;
import org.example.service.AuthService;

public class AuthActions {
  private final ConsoleIo io;
  private final AuthService authService;

  public AuthActions(ConsoleIo io, AuthService authService) {
    this.io = io;
    this.authService = authService;
  }

  public void register() {
    String identifier = io.readLine("Email or mobile number");
    authService.checkIdentifierAvailable(identifier);
    String password = io.readLine("Password");
    User user = authService.register(identifier, password);
    io.println("✓ Account created: " + user.getIdentifier());
  }

  public void login() {
    String identifier = io.readLine("Email or mobile number");
    Preconditions.requireText(identifier, "Email/mobile number must not be blank.");
    String password = io.readLine("Password");
    User user = authService.login(identifier, password);
    io.println("✓ Welcome, " + user.getDisplayName());
  }

  public void logout() {
    authService.logout();
    io.println("✓ You are signed out.");
  }

  public void recoverPassword() {
    String identifier = io.readLine("Registered email or mobile number");
    authService.checkRecoveryAvailable(identifier);
    String newPassword = io.readLine("New password");
    authService.resetPassword(identifier, newPassword);
    io.println("✓ New password saved.");
  }
}
