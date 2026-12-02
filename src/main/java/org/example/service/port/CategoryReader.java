package org.example.service.port;

import org.example.model.entity.Category;

import java.util.List;

public interface CategoryReader {
  List<Category> listActive();

  Category requireById(String categoryId);

  Category requireActiveById(String categoryId);
}
