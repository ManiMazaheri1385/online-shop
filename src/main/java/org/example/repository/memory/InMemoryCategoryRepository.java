package org.example.repository.memory;

import org.example.model.entity.Category;
import org.example.repository.CategoryRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class InMemoryCategoryRepository implements CategoryRepository {
  private final Map<String, Category> categories = new LinkedHashMap<>();

  @Override
  public Category save(Category category) {
    Objects.requireNonNull(category, "category must not be null");
    categories.put(category.getId(), category);
    return category;
  }

  @Override
  public Optional<Category> findById(String categoryId) {
    return Optional.ofNullable(categories.get(categoryId));
  }

  @Override
  public List<Category> findActive() {
    return categories.values().stream()
        .filter(Category::isActive)
        .toList();
  }
}
