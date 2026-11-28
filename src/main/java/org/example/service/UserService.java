package org.example.service;

import org.example.model.entity.Address;
import org.example.model.entity.User;
import org.example.model.enums.UserRole;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.NotFoundException;
import org.example.model.value.AddressData;
import org.example.model.value.ContactIdentifier;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class UserService {
  private final Map<String, User> usersById = new LinkedHashMap<>();
  private final SessionContext session;
  private final PasswordHasher hasher;

  public UserService(SessionContext session, PasswordHasher hasher) {
    this.session = session;
    this.hasher = hasher;
  }

  public User register(String rawIdentifier, String rawPassword) {
    return registerWithRole(rawIdentifier, rawPassword, UserRole.CUSTOMER);
  }

  public User registerWithRole(String rawIdentifier, String rawPassword, UserRole role) {
    ContactIdentifier identifier = ContactIdentifier.parse(rawIdentifier);
    requireAvailable(identifier);
    User user = new User(identifier, hasher.hash(rawPassword), role);
    usersById.put(user.getId(), user);
    return user;
  }

  public void checkIdentifierAvailable(String rawIdentifier) {
    requireAvailable(ContactIdentifier.parse(rawIdentifier));
  }

  private void requireAvailable(ContactIdentifier identifier) {
    if (findByIdentifier(identifier).isPresent()) {
      throw new BusinessRuleException("This email or mobile number is already registered.");
    }
  }

  public Optional<User> findByIdentifier(ContactIdentifier identifier) {
    return usersById.values().stream().filter(user -> user.matches(identifier)).findFirst();
  }

  public User viewProfile() {
    return session.requireLoggedIn();
  }

  public User updateProfile(String fullName, String email, String phone) {
    User user = session.requireLoggedIn();
    user.updateProfile(fullName, email, phone);
    return user;
  }

  public Address addAddress(AddressData data) {
    User user = session.requireCustomer();
    Address address = new Address(data.getRecipientName(), data.getPhone(), data.getCountry(),
        data.getCity(), data.getStreet(), data.getPostalCode(), data.getTitle());
    user.addAddress(address);
    if (data.isMakeDefault()) {
      user.setDefaultAddress(address.getId());
    }
    return address;
  }

  public Address updateAddress(String addressId, AddressData data) {
    User user = session.requireCustomer();
    Address address = user.requireAddress(addressId);
    address.update(data.getRecipientName(), data.getPhone(), data.getCountry(),
        data.getCity(), data.getStreet(), data.getPostalCode(), data.getTitle());
    if (data.isMakeDefault()) {
      user.setDefaultAddress(addressId);
    }
    return address;
  }

  public Address requireAddress(String addressId) {
    return session.requireCustomer().requireAddress(addressId);
  }

  public void deleteAddress(String addressId) {
    session.requireCustomer().removeAddress(addressId);
  }

  public List<Address> listAddresses() {
    return session.requireCustomer().getAddresses();
  }

  public User requireById(String userId) {
    User user = usersById.get(userId);
    if (user == null) {
      throw new NotFoundException("The user was not found.");
    }
    return user;
  }
}
