package org.example.service.port;

import org.example.model.entity.Product;
import org.example.model.enums.SortOption;
import org.example.model.value.ProductFilter;

import java.util.List;

public interface ProductCatalogReader {
  List<Product> listActiveProducts();

  Product requireById(String productId);

  List<Product> listByCategory(String categoryId);

  List<Product> search(String query);

  List<Product> filter(ProductFilter filter);

  List<Product> sort(List<Product> source, SortOption option);
}
