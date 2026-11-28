package org.example.model.enums;

public enum SortOption {
  CHEAPEST("Cheapest"),
  MOST_EXPENSIVE("Most expensive"),
  NEWEST("Newest"),
  MOST_POPULAR("Most popular"),
  HIGHEST_RATED("Highest rated");

  private final String displayName;

  SortOption(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }
}
