package org.example.service;

import org.example.model.Preconditions;
import org.example.model.entity.User;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.value.ContactIdentifier;

public class AuthService {
  private static final String WRONG_CREDENTIALS = "The sign-in details are incorrect.";

  private final UserService userService;
  private final SessionContext session;
  private final PasswordHasher hasher;

  public AuthService(UserService userService, SessionContext session, PasswordHasher hasher) {
    this.userService = userService;
    this.session = session;
    this.hasher = hasher;
  }

  public User register(String rawIdentifier, String rawPassword) {
    return userService.register(rawIdentifier, rawPassword);
  }

  public void checkIdentifierAvailable(String rawIdentifier) {
    userService.checkIdentifierAvailable(rawIdentifier);
  }

  public User login(String rawIdentifier, String rawPassword) {
    Preconditions.requireText(rawIdentifier, "Email/mobile number and password must not be blank.");
    Preconditions.requireText(rawPassword, "Email/mobile number and password must not be blank.");
    User user = findUserOrFail(rawIdentifier);
    if (!hasher.matches(rawPassword, user.getPassword())) {
      throw new BusinessRuleException(WRONG_CREDENTIALS);
    }
    session.start(user);
    return user;
  }

  private User findUserOrFail(String rawIdentifier) {
    try {
      return userService.findByIdentifier(ContactIdentifier.parse(rawIdentifier))
          .orElseThrow(() -> new BusinessRuleException(WRONG_CREDENTIALS));
    } catch (ValidationException ignored) {
      // Return the same generic error for all login failures to prevent user enumeration attacks.
      throw new BusinessRuleException(WRONG_CREDENTIALS);
    }
  }

  public void logout() {
    session.requireLoggedIn();
    session.end();
  }

  public User checkRecoveryAvailable(String rawIdentifier) {
    ContactIdentifier identifier = ContactIdentifier.parse(rawIdentifier);
    return userService.findByIdentifier(identifier).orElseThrow(
        () -> new NotFoundException("This email or mobile number is not registered."));
  }

  public void resetPassword(String rawIdentifier, String newPassword) {
    User user = checkRecoveryAvailable(rawIdentifier);
    user.changePassword(hasher.hash(newPassword));
  }
}
