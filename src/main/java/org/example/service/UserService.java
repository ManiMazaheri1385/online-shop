package org.example.service;

import org.example.model.entity.User;
import org.example.model.enums.UserRole;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.NotFoundException;
import org.example.model.value.ContactIdentifier;
import org.example.repository.UserRepository;
import org.example.service.port.PasswordEncoder;
import org.example.service.port.SessionReader;

import java.util.Optional;

public class UserService {
  private final UserRepository userRepository;
  private final SessionReader session;
  private final PasswordEncoder passwordEncoder;

  public UserService(UserRepository userRepository, SessionReader session,
      PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.session = session;
    this.passwordEncoder = passwordEncoder;
  }

  public User register(String rawIdentifier, String rawPassword) {
    return registerWithRole(rawIdentifier, rawPassword, UserRole.CUSTOMER);
  }

  public User registerWithRole(String rawIdentifier, String rawPassword, UserRole role) {
    ContactIdentifier identifier = ContactIdentifier.parse(rawIdentifier);
    requireAvailable(identifier);
    User user = new User(identifier, passwordEncoder.hash(rawPassword), role);
    return userRepository.save(user);
  }

  public void checkIdentifierAvailable(String rawIdentifier) {
    requireAvailable(ContactIdentifier.parse(rawIdentifier));
  }

  private void requireAvailable(ContactIdentifier identifier) {
    if (userRepository.findByIdentifier(identifier).isPresent()) {
      throw new BusinessRuleException("This email or mobile number is already registered.");
    }
  }

  public Optional<User> findByIdentifier(ContactIdentifier identifier) {
    return userRepository.findByIdentifier(identifier);
  }

  public User viewProfile() {
    return session.requireLoggedIn();
  }

  public User updateProfile(String fullName, String email, String phone) {
    User user = session.requireLoggedIn();
    user.updateProfile(fullName, email, phone);
    return userRepository.save(user);
  }

  public User requireById(String userId) {
    return userRepository.findById(userId)
        .orElseThrow(() -> new NotFoundException("The user was not found."));
  }

  public User save(User user) {
    return userRepository.save(user);
  }
}
