package org.example.service;

import org.example.model.entity.Product;
import org.example.model.entity.StockChange;
import org.example.model.entity.User;
import org.example.model.exception.ValidationException;
import org.example.repository.ProductRepository;
import org.example.repository.StockChangeRepository;
import org.example.service.port.InventoryRecorder;
import org.example.service.port.ProductAdminOperations;
import org.example.service.port.SessionReader;

import java.util.List;

public class InventoryService implements InventoryRecorder {
  private final ProductAdminOperations productOperations;
  private final ProductRepository productRepository;
  private final StockChangeRepository stockChangeRepository;
  private final SessionReader session;

  public InventoryService(ProductAdminOperations productOperations,
      ProductRepository productRepository, StockChangeRepository stockChangeRepository,
      SessionReader session) {
    this.productOperations = productOperations;
    this.productRepository = productRepository;
    this.stockChangeRepository = stockChangeRepository;
    this.session = session;
  }

  public List<Product> viewInventory() {
    return productOperations.listAllProducts();
  }

  public StockChange changeStock(String productId, int delta) {
    User admin = session.requireAdmin();
    if (delta == 0) {
      throw new ValidationException("The stock change must not be zero.");
    }
    return changeAndRecord(productId, delta, admin.getId());
  }

  @Override
  public StockChange recordSale(String productId, int quantity, String orderId) {
    return changeAndRecord(productId, -quantity, "ORDER:" + orderId);
  }

  private StockChange changeAndRecord(String productId, int delta, String performedBy) {
    Product product = productOperations.requireById(productId);
    product.changeStock(delta);
    productRepository.save(product);
    StockChange record = new StockChange(productId, delta, product.getStock(), performedBy);
    return stockChangeRepository.save(record);
  }

  public List<StockChange> historyOf(String productId) {
    session.requireAdmin();
    return stockChangeRepository.findByProductId(productId);
  }
}
