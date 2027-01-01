package org.example.service;

import org.example.model.entity.Order;
import org.example.model.entity.Product;
import org.example.model.entity.User;
import org.example.model.value.OrderItem;
import org.example.repository.ProductRepository;
import org.example.service.port.CartClearer;
import org.example.service.port.InventoryRecorder;
import org.example.service.port.OrderFulfillmentHandler;
import org.example.service.port.ProductCatalogReader;
import org.example.service.port.SessionReader;

public class OrderFulfillmentService implements OrderFulfillmentHandler {
  private final ProductCatalogReader productCatalog;
  private final ProductRepository productRepository;
  private final InventoryRecorder inventoryRecorder;
  private final CartClearer cartClearer;
  private final SessionReader session;

  public OrderFulfillmentService(ProductCatalogReader productCatalog,
      ProductRepository productRepository, InventoryRecorder inventoryRecorder,
      CartClearer cartClearer, SessionReader session) {
    this.productCatalog = productCatalog;
    this.productRepository = productRepository;
    this.inventoryRecorder = inventoryRecorder;
    this.cartClearer = cartClearer;
    this.session = session;
  }

  @Override
  public void fulfill(Order order) {
    for (OrderItem item : order.getItems()) {
      Product product = productCatalog.requireById(item.getProductId());
      inventoryRecorder.recordSale(
          item.getProductId(), item.getQuantity().getValue(), order.getId());
      product.recordPurchase(item.getQuantity().getValue());
      productRepository.save(product);
    }
    User customer = session.requireLoggedIn();
    if (order.isOwnedBy(customer.getId())) {
      cartClearer.clearCart();
    }
  }
}
