package org.example.service;

import org.example.model.entity.Category;
import org.example.model.exception.NotFoundException;
import org.example.repository.CategoryRepository;
import org.example.service.port.CategoryReader;

import java.util.List;

public class CategoryService implements CategoryReader {
  private final CategoryRepository categoryRepository;

  public CategoryService(CategoryRepository categoryRepository) {
    this.categoryRepository = categoryRepository;
  }

  public Category addCategory(String name) {
    return categoryRepository.save(new Category(name));
  }

  @Override
  public List<Category> listActive() {
    return categoryRepository.findActive();
  }

  @Override
  public Category requireById(String categoryId) {
    return categoryRepository.findById(categoryId)
        .orElseThrow(() -> new NotFoundException("The category does not exist."));
  }

  @Override
  public Category requireActiveById(String categoryId) {
    Category category = requireById(categoryId);
    if (!category.isActive()) {
      throw new NotFoundException("The category does not exist.");
    }
    return category;
  }
}
