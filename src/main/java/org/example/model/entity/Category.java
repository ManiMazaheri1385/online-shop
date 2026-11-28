package org.example.model.entity;

import org.example.model.IdGenerator;
import org.example.model.Preconditions;

public class Category {
  private final String id;
  private String name;
  private boolean active = true;

  public Category(String name) {
    this.id = IdGenerator.next("CAT");
    this.name = Preconditions.requireText(name, "Category name must not be blank.");
  }

  public void deactivate() {
    this.active = false;
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public boolean isActive() {
    return active;
  }
}
