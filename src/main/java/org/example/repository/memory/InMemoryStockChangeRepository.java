package org.example.repository.memory;

import org.example.model.entity.StockChange;
import org.example.repository.StockChangeRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class InMemoryStockChangeRepository implements StockChangeRepository {
  private final List<StockChange> history = new ArrayList<>();

  @Override
  public StockChange save(StockChange record) {
    history.add(record);
    return record;
  }

  @Override
  public List<StockChange> findByProductId(String productId) {
    return history.stream()
        .filter(change -> change.getProductId().equals(productId))
        .collect(Collectors.toList());
  }
}
