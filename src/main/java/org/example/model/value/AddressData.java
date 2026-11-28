package org.example.model.value;

public final class AddressData {
  private final String recipientName;
  private final String phone;
  private final String country;
  private final String city;
  private final String street;
  private final String postalCode;
  private final String title;
  private final boolean makeDefault;

  public AddressData(String recipientName, String phone, String country, String city,
      String street, String postalCode, String title, boolean makeDefault) {
    this.recipientName = recipientName;
    this.phone = phone;
    this.country = country;
    this.city = city;
    this.street = street;
    this.postalCode = postalCode;
    this.title = title;
    this.makeDefault = makeDefault;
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

  public boolean isMakeDefault() {
    return makeDefault;
  }
}
