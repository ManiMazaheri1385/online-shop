package org.example.service;

import org.example.model.entity.Address;
import org.example.model.entity.User;
import org.example.model.value.AddressData;
import org.example.repository.UserRepository;
import org.example.service.port.SessionReader;

import java.util.List;

public class AddressService {
  private final UserRepository userRepository;
  private final SessionReader session;

  public AddressService(UserRepository userRepository, SessionReader session) {
    this.userRepository = userRepository;
    this.session = session;
  }

  public Address addAddress(AddressData data) {
    User user = session.requireCustomer();
    Address address = new Address(data.getRecipientName(), data.getPhone(), data.getCountry(),
        data.getCity(), data.getStreet(), data.getPostalCode(), data.getTitle());
    user.addAddress(address);
    if (data.isMakeDefault()) {
      user.setDefaultAddress(address.getId());
    }
    userRepository.save(user);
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
    userRepository.save(user);
    return address;
  }

  public Address requireAddress(String addressId) {
    return session.requireCustomer().requireAddress(addressId);
  }

  public void deleteAddress(String addressId) {
    User user = session.requireCustomer();
    user.removeAddress(addressId);
    userRepository.save(user);
  }

  public List<Address> listAddresses() {
    return session.requireCustomer().getAddresses();
  }
}
