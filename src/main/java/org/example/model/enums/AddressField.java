package org.example.model.enums;

import org.example.model.Preconditions;
import org.example.model.exception.ValidationException;

import java.util.regex.Pattern;

public enum AddressField {
  RECIPIENT_NAME("Recipient name"),
  PHONE("Phone number"),
  COUNTRY("Country"),
  CITY("City"),
  STREET("Street address"),
  POSTAL_CODE("Postal code"),
  TITLE("Address title");

  private static final Pattern PHONE_FORMAT = Pattern.compile("^\\+?\\d{8,15}$");
  private static final Pattern POSTAL_CODE_FORMAT = Pattern.compile("^\\d{10}$");

  private final String label;

  AddressField(String label) {
    this.label = label;
  }

  public String validate(String raw) {
    String text = Preconditions.requireText(raw, label + " must not be blank.");
    if (this == PHONE && !PHONE_FORMAT.matcher(text).matches()) {
      throw new ValidationException("Phone number must have 8 to 15 digits and may start with +.");
    }
    if (this == POSTAL_CODE && !POSTAL_CODE_FORMAT.matcher(text).matches()) {
      throw new ValidationException("Postal code must have exactly 10 digits.");
    }
    return text;
  }
}
