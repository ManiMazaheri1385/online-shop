package org.example.service.port;

public interface PurchaseVerifier {
  boolean hasPurchased(String userId, String productId);
}
