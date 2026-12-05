package org.example.cli;

import org.example.model.entity.Address;
import org.example.model.entity.User;

import java.util.List;

public class AccountView {
  private final ConsoleWriter writer;

  public AccountView(ConsoleWriter writer) {
    this.writer = writer;
  }

  public void showAddresses(List<Address> addresses) {
    if (addresses.isEmpty()) {
      writer.println("There are no addresses yet.");
      return;
    }
    addresses.forEach(address -> writer.println(address.getId() + " | " + formatAddress(address)));
  }

  public static String formatAddress(Address a) {
    return String.format("%s%s - %s, %s, %s, postal code %s, recipient %s (%s)",
        a.getTitle(), a.isDefaultAddress() ? " [default]" : "", a.getCountry(), a.getCity(),
        a.getStreet(), a.getPostalCode(), a.getRecipientName(), a.getPhone());
  }

  public void showProfile(User user) {
    writer.println("Name: " + (user.getFullName().isEmpty() ? "-" : user.getFullName()));
    writer.println("Email: " + (user.getEmail() == null ? "-" : user.getEmail()));
    writer.println("Mobile: " + (user.getPhone() == null ? "-" : user.getPhone()));
    writer.println("Role: " + user.getRole().getDisplayName());
    writer.println("(the password is never shown)");
  }
}
