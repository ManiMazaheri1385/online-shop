package org.example.model.entity;

import org.example.model.IdGenerator;
import org.example.model.Preconditions;
import org.example.model.enums.ContactType;
import org.example.model.enums.UserRole;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.value.ContactIdentifier;
import org.example.model.value.HashedPassword;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class User {
  private final String id;
  private final ContactIdentifier identifier;
  private final UserRole role;
  private final LocalDateTime createdAt;
  private final List<Address> addresses = new ArrayList<>();
  private HashedPassword password;
  private String fullName = "";
  private String email;
  private String phone;
  private boolean active = true;

  public User(ContactIdentifier identifier, HashedPassword password, UserRole role) {
    this.id = IdGenerator.next("USR");
    this.identifier = Objects.requireNonNull(identifier);
    this.password = Objects.requireNonNull(password);
    this.role = Objects.requireNonNull(role);
    this.createdAt = LocalDateTime.now();
    copyIdentifierToProfile();
  }

  private void copyIdentifierToProfile() {
    if (identifier.getType() == ContactType.EMAIL) {
      this.email = identifier.getValue();
    } else {
      this.phone = identifier.getValue();
    }
  }

  public static String requireFullName(String raw) {
    return Preconditions.requireText(raw, "Full name must not be blank.");
  }

  public static String normalizeOptionalEmail(String raw) {
    return parseOptional(raw, ContactType.EMAIL, "The email address is not valid.");
  }

  public static String normalizeOptionalMobile(String raw) {
    return parseOptional(raw, ContactType.MOBILE, "The mobile number is not valid.");
  }

  public void updateProfile(String newFullName, String newEmail, String newPhone) {
    String validName = requireFullName(newFullName);
    String validEmail = normalizeOptionalEmail(newEmail);
    String validPhone = normalizeOptionalMobile(newPhone);
    if (validEmail == null && validPhone == null) {
      throw new ValidationException("At least an email or a mobile number must be given.");
    }
    // All-or-nothing update. If any field fails validation, no changes are applied.
    this.fullName = validName;
    this.email = validEmail;
    this.phone = validPhone;
  }

  private static String parseOptional(String raw, ContactType expectedType, String message) {
    if (raw == null || raw.isBlank()) {
      return null;
    }
    ContactIdentifier parsed = ContactIdentifier.parse(raw);
    if (parsed.getType() != expectedType) {
      throw new ValidationException(message);
    }
    return parsed.getValue();
  }

  public void changePassword(HashedPassword newPassword) {
    this.password = Objects.requireNonNull(newPassword);
  }

  public void addAddress(Address address) {
    Objects.requireNonNull(address);
    // A customer with addresses must always have a default address ready for checkout.
    if (addresses.isEmpty()) {
      address.markAsDefault();
    }
    addresses.add(address);
  }

  public void setDefaultAddress(String addressId) {
    clearDefaultAddress();
    requireAddress(addressId).markAsDefault();
  }

  private void clearDefaultAddress() {
    for (Address a : addresses) {
      a.unmarkAsDefault();
    }
  }

  public void removeAddress(String addressId) {
    Address target = requireAddress(addressId);
    boolean wasDefault = target.isDefaultAddress();
    addresses.remove(target);
    // If the default address is removed, promote the next one so a default always exists.
    if (wasDefault && !addresses.isEmpty()) {
      addresses.get(0).markAsDefault();
    }
  }

  public Address requireAddress(String addressId) {
    return findAddress(addressId).orElseThrow(
        () -> new NotFoundException("Address '" + addressId + "' does not belong to this user."));
  }

  public Optional<Address> findAddress(String addressId) {
    return addresses.stream().filter(a -> a.getId().equals(addressId)).findFirst();
  }

  public boolean ownsAddress(String addressId) {
    return findAddress(addressId).isPresent();
  }

  public boolean matches(ContactIdentifier other) {
    return identifier.equals(other);
  }

  public boolean isAdmin() {
    return role == UserRole.ADMIN;
  }

  public String getDisplayName() {
    return fullName.isBlank() ? identifier.getValue() : fullName;
  }

  public String getId() {
    return id;
  }

  public ContactIdentifier getIdentifier() {
    return identifier;
  }

  public UserRole getRole() {
    return role;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public List<Address> getAddresses() {
    return List.copyOf(addresses);
  }

  public HashedPassword getPassword() {
    return password;
  }

  public String getFullName() {
    return fullName;
  }

  public String getEmail() {
    return email;
  }

  public String getPhone() {
    return phone;
  }

  public boolean isActive() {
    return active;
  }
}
