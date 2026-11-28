package org.example.cli;

import org.example.model.entity.User;
import org.example.model.enums.AddressField;
import org.example.model.value.AddressData;
import org.example.service.ShopContext;

import java.util.ArrayList;
import java.util.List;

public class ProfileMenu extends Menu {
  private final ShopContext shop;
  private final ConsoleView view;

  public ProfileMenu(ConsoleIo io, ShopContext shop, ConsoleView view) {
    super(io);
    this.shop = shop;
    this.view = view;
  }

  @Override
  protected String title() {
    return shop.getSession().isAdminSignedIn() ? "Profile" : "Profile and addresses";
  }

  @Override
  protected List<MenuItem> items() {
    List<MenuItem> items = new ArrayList<>();
    items.add(
        new MenuItem("View profile", () -> view.showProfile(shop.getUserService().viewProfile())));
    items.add(new MenuItem("Edit profile", this::editProfile));
    if (!shop.getSession().isAdminSignedIn()) {
      items.add(new MenuItem("View addresses", this::showAddresses));
      items.add(new MenuItem("Add an address", this::addAddress));
      items.add(new MenuItem("Edit an address", this::editAddress));
      items.add(new MenuItem("Delete an address", this::deleteAddress));
    }
    return items;
  }

  private void showAddresses() {
    view.showAddresses(shop.getUserService().listAddresses());
  }

  private void editProfile() {
    String fullName = User.requireFullName(io.readLine("Full name"));
    String email = User.normalizeOptionalEmail(io.readOptionalText("Email"));
    String phone = User.normalizeOptionalMobile(io.readOptionalText("Mobile number"));
    shop.getUserService().updateProfile(fullName, email, phone);
    io.println("✓ Profile updated.");
  }

  private void addAddress() {
    shop.getUserService().addAddress(readAddress());
    io.println("✓ Address added.");
  }

  private void editAddress() {
    String id = io.readLine("Address id");
    shop.getUserService().requireAddress(id);
    shop.getUserService().updateAddress(id, readAddress());
    io.println("✓ Address updated.");
  }

  private void deleteAddress() {
    String id = io.readLine("Address id");
    shop.getUserService().deleteAddress(id);
    io.println("✓ Address deleted.");
  }

  private AddressData readAddress() {
    String recipient = AddressField.RECIPIENT_NAME.validate(io.readLine("Recipient name"));
    String phone = AddressField.PHONE.validate(io.readLine("Phone number"));
    String country = AddressField.COUNTRY.validate(io.readLine("Country"));
    String city = AddressField.CITY.validate(io.readLine("City"));
    String street = AddressField.STREET.validate(io.readLine("Street address"));
    String postalCode = AddressField.POSTAL_CODE.validate(io.readLine("Postal code (10 digits)"));
    String title = AddressField.TITLE.validate(io.readLine("Address title"));
    boolean makeDefault = io.askYesNo("Make it the default address?");
    return new AddressData(recipient, phone, country, city, street, postalCode, title, makeDefault);
  }
}
