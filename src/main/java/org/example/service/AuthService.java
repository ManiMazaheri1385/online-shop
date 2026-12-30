package org.example.service;

import org.example.model.Preconditions;
import org.example.model.entity.User;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.value.ContactIdentifier;
import org.example.service.port.PasswordEncoder;
import org.example.service.port.SessionManager;

public class AuthService {
  private static final String WRONG_CREDENTIALS = "The sign-in details are incorrect.";

  private final UserService userService;
  private final SessionManager session;
  private final PasswordEncoder passwordEncoder;

  public AuthService(UserService userService, SessionManager session,
      PasswordEncoder passwordEncoder) {
    this.userService = userService;
    this.session = session;
    this.passwordEncoder = passwordEncoder;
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
    if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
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
    user.changePassword(passwordEncoder.hash(newPassword));
    userService.save(user);
  }
}
