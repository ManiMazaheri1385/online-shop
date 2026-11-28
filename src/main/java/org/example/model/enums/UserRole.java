package org.example.model.enums;

public enum UserRole {
  CUSTOMER("Customer"),
  ADMIN("Admin");

  private final String displayName;

  UserRole(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }
}
