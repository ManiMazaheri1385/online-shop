package org.example.repository;

import org.example.model.entity.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {
  Category save(Category category);

  Optional<Category> findById(String categoryId);

  List<Category> findAll();
}
