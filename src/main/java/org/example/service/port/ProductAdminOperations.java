package org.example.service.port;

import org.example.model.entity.Product;

import java.util.List;

public interface ProductAdminOperations {
  Product requireById(String productId);

  Product createProduct(String name, String description, String brand, long price,
      int stock, String categoryId, List<String> imageUrls);

  Product editProduct(String productId, String name, String description, String brand,
      long price, int stock, String categoryId);

  void deactivateProduct(String productId);

  List<Product> listAllProducts();
}
