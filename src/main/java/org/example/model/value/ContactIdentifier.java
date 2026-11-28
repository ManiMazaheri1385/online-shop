package org.example.model.value;

import org.example.model.enums.ContactType;
import org.example.model.exception.ValidationException;

import java.util.Objects;
import java.util.regex.Pattern;

public final class ContactIdentifier {
  private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
  private static final Pattern MOBILE = Pattern.compile("^(\\+98|0)?9\\d{9}$");

  private final ContactType type;
  private final String value;

  private ContactIdentifier(ContactType type, String value) {
    this.type = type;
    this.value = value;
  }

  public static ContactIdentifier parse(String raw) {
    if (raw == null || raw.isBlank()) {
      throw new ValidationException("Email or mobile number must not be blank.");
    }
    String text = raw.trim();
    if (text.contains("@")) {
      return parseEmail(text);
    }
    return parseMobile(text);
  }

  private static ContactIdentifier parseEmail(String text) {
    if (!EMAIL.matcher(text).matches()) {
      throw new ValidationException("The email address is not valid.");
    }
    // Emails are case-insensitive. Lowercase prevents duplicate accounts with different capital letters.
    return new ContactIdentifier(ContactType.EMAIL, text.toLowerCase());
  }

  private static ContactIdentifier parseMobile(String text) {
    if (!MOBILE.matcher(text).matches()) {
      throw new ValidationException("The mobile number is not valid.");
    }
    String digits = text.replaceFirst("^(\\+98|0)", "");
    // Iranian mobile numbers can start with +98 or 0. Normalizing to 0 ensures both match the same user.
    return new ContactIdentifier(ContactType.MOBILE, "0" + digits);
  }

  public ContactType getType() {
    return type;
  }

  public String getValue() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof ContactIdentifier && ((ContactIdentifier) other).value.equals(value);
  }

  @Override
  public int hashCode() {
    return Objects.hash(value);
  }

  @Override
  public String toString() {
    return value;
  }
}
