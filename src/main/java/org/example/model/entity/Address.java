package org.example.model.entity;

import org.example.model.IdGenerator;
import org.example.model.enums.AddressField;

public class Address {
  private final String id;
  private String recipientName;
  private String phone;
  private String country;
  private String city;
  private String street;
  private String postalCode;
  private String title;
  private boolean defaultAddress;

  public Address(String recipientName, String phone, String country, String city,
      String street, String postalCode, String title) {
    this.id = IdGenerator.next("ADR");
    apply(recipientName, phone, country, city, street, postalCode, title);
  }

  public void update(String recipientName, String phone, String country, String city,
      String street, String postalCode, String title) {
    apply(recipientName, phone, country, city, street, postalCode, title);
  }

  private void apply(String recipientName, String phone, String country, String city,
      String street, String postalCode, String title) {
    String validRecipient = AddressField.RECIPIENT_NAME.validate(recipientName);
    String validPhone = AddressField.PHONE.validate(phone);
    String validCountry = AddressField.COUNTRY.validate(country);
    String validCity = AddressField.CITY.validate(city);
    String validStreet = AddressField.STREET.validate(street);
    String validTitle = AddressField.TITLE.validate(title);
    String validPostalCode = AddressField.POSTAL_CODE.validate(postalCode);
    this.recipientName = validRecipient;
    this.phone = validPhone;
    this.country = validCountry;
    this.city = validCity;
    this.street = validStreet;
    this.postalCode = validPostalCode;
    this.title = validTitle;
  }

  public void markAsDefault() {
    this.defaultAddress = true;
  }

  public void unmarkAsDefault() {
    this.defaultAddress = false;
  }

  public String getId() {
    return id;
  }

  public String getRecipientName() {
    return recipientName;
  }

  public String getPhone() {
    return phone;
  }

  public String getCountry() {
    return country;
  }

  public String getCity() {
    return city;
  }

  public String getStreet() {
    return street;
  }

  public String getPostalCode() {
    return postalCode;
  }

  public String getTitle() {
    return title;
  }

  public boolean isDefaultAddress() {
    return defaultAddress;
  }
}
