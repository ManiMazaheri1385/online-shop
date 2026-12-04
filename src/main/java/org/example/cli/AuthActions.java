package org.example.cli;

import org.example.model.Preconditions;
import org.example.model.entity.User;
import org.example.service.AuthService;

public class AuthActions {
  private final ConsoleReader reader;
  private final ConsoleWriter writer;
  private final AuthService authService;

  public AuthActions(ConsoleReader reader, ConsoleWriter writer, AuthService authService) {
    this.reader = reader;
    this.writer = writer;
    this.authService = authService;
  }

  public void register() {
    String identifier = reader.readLine("Email or mobile number");
    authService.checkIdentifierAvailable(identifier);
    String password = reader.readLine("Password");
    User user = authService.register(identifier, password);
    writer.println("✓ Account created: " + user.getIdentifier());
  }

  public void login() {
    String identifier = reader.readLine("Email or mobile number");
    Preconditions.requireText(identifier, "Email/mobile number must not be blank.");
    String password = reader.readLine("Password");
    User user = authService.login(identifier, password);
    writer.println("✓ Welcome, " + user.getDisplayName());
  }

  public void logout() {
    authService.logout();
    writer.println("✓ You are signed out.");
  }

  public void recoverPassword() {
    String identifier = reader.readLine("Registered email or mobile number");
    authService.checkRecoveryAvailable(identifier);
    String newPassword = reader.readLine("New password");
    authService.resetPassword(identifier, newPassword);
    writer.println("✓ New password saved.");
  }
}
