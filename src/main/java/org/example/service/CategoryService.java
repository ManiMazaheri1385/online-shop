package org.example.service;

import org.example.model.entity.Category;
import org.example.model.exception.NotFoundException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CategoryService {
  private final Map<String, Category> categories = new LinkedHashMap<>();

  public Category addCategory(String name) {
    Category category = new Category(name);
    categories.put(category.getId(), category);
    return category;
  }

  public List<Category> listActive() {
    return categories.values().stream().filter(Category::isActive).collect(Collectors.toList());
  }

  public Category requireById(String categoryId) {
    Category category = categories.get(categoryId);
    if (category == null) {
      throw new NotFoundException("The category does not exist.");
    }
    return category;
  }

  public Category requireActiveById(String categoryId) {
    Category category = requireById(categoryId);
    if (!category.isActive()) {
      throw new NotFoundException("The category does not exist.");
    }
    return category;
  }
}
