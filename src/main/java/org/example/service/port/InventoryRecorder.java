package org.example.service.port;

import org.example.model.entity.StockChange;

public interface InventoryRecorder {
  StockChange recordSale(String productId, int quantity, String orderId);
}
