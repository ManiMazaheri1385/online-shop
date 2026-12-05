package org.example.cli;

import org.example.model.entity.User;
import org.example.model.enums.AddressField;
import org.example.model.value.AddressData;
import org.example.service.AddressService;
import org.example.service.UserService;
import org.example.service.port.SessionReader;

import java.util.ArrayList;
import java.util.List;

public class ProfileMenu extends Menu {
  private final UserService userService;
  private final AddressService addressService;
  private final SessionReader session;
  private final AccountView accountView;

  public ProfileMenu(ConsoleReader reader, ConsoleWriter writer, UserService userService,
      AddressService addressService, SessionReader session, AccountView accountView) {
    super(reader, writer);
    this.userService = userService;
    this.addressService = addressService;
    this.session = session;
    this.accountView = accountView;
  }

  @Override
  protected String title() {
    return session.isAdminSignedIn() ? "Profile" : "Profile and addresses";
  }

  @Override
  protected List<MenuItem> items() {
    List<MenuItem> items = new ArrayList<>();
    items.add(new MenuItem("View profile", () -> accountView.showProfile(userService.viewProfile())));
    items.add(new MenuItem("Edit profile", this::editProfile));
    if (!session.isAdminSignedIn()) {
      items.add(new MenuItem("View addresses", this::showAddresses));
      items.add(new MenuItem("Add an address", this::addAddress));
      items.add(new MenuItem("Edit an address", this::editAddress));
      items.add(new MenuItem("Delete an address", this::deleteAddress));
    }
    return items;
  }

  private void showAddresses() {
    accountView.showAddresses(addressService.listAddresses());
  }

  private void editProfile() {
    String fullName = User.requireFullName(reader.readLine("Full name"));
    String email = User.normalizeOptionalEmail(reader.readOptionalText("Email"));
    String phone = User.normalizeOptionalMobile(reader.readOptionalText("Mobile number"));
    userService.updateProfile(fullName, email, phone);
    writer.println("✓ Profile updated.");
  }

  private void addAddress() {
    addressService.addAddress(readAddress());
    writer.println("✓ Address added.");
  }

  private void editAddress() {
    String id = reader.readLine("Address id");
    addressService.requireAddress(id);
    addressService.updateAddress(id, readAddress());
    writer.println("✓ Address updated.");
  }

  private void deleteAddress() {
    String id = reader.readLine("Address id");
    addressService.deleteAddress(id);
    writer.println("✓ Address deleted.");
  }

  private AddressData readAddress() {
    String recipient = AddressField.RECIPIENT_NAME.validate(reader.readLine("Recipient name"));
    String phone = AddressField.PHONE.validate(reader.readLine("Phone number"));
    String country = AddressField.COUNTRY.validate(reader.readLine("Country"));
    String city = AddressField.CITY.validate(reader.readLine("City"));
    String street = AddressField.STREET.validate(reader.readLine("Street address"));
    String postalCode = AddressField.POSTAL_CODE.validate(reader.readLine("Postal code (10 digits)"));
    String title = AddressField.TITLE.validate(reader.readLine("Address title"));
    boolean makeDefault = reader.askYesNo("Make it the default address?");
    return new AddressData(recipient, phone, country, city, street, postalCode, title, makeDefault);
  }
}
