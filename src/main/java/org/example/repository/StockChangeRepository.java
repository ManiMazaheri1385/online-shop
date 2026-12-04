package org.example.repository;

import org.example.model.entity.StockChange;

import java.util.List;

public interface StockChangeRepository {
  StockChange save(StockChange record);

  List<StockChange> findByProductId(String productId);
}
