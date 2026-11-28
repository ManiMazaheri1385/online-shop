package org.example.service;

import org.example.model.entity.Product;
import org.example.model.entity.StockChange;
import org.example.model.entity.User;
import org.example.model.exception.ValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class InventoryService {
  private final ProductService productService;
  private final SessionContext session;
  private final List<StockChange> history = new ArrayList<>();

  public InventoryService(ProductService productService, SessionContext session) {
    this.productService = productService;
    this.session = session;
  }

  public List<Product> viewInventory() {
    return productService.listAllProducts();
  }

  public StockChange changeStock(String productId, int delta) {
    User admin = session.requireAdmin();
    if (delta == 0) {
      throw new ValidationException("The stock change must not be zero.");
    }
    return changeAndRecord(productId, delta, admin.getId());
  }

  public StockChange recordSale(String productId, int quantity, String orderId) {
    return changeAndRecord(productId, -quantity, "ORDER:" + orderId);
  }

  private StockChange changeAndRecord(String productId, int delta, String performedBy) {
    Product product = productService.requireById(productId);
    product.changeStock(delta);
    StockChange record = new StockChange(productId, delta, product.getStock(), performedBy);
    history.add(record);
    return record;
  }

  public List<StockChange> historyOf(String productId) {
    session.requireAdmin();
    return history.stream()
        .filter(change -> change.getProductId().equals(productId))
        .collect(Collectors.toList());
  }
}
