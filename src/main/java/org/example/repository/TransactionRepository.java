package org.example.repository;

public interface TransactionRepository {
  boolean contains(String transactionId);

  void record(String transactionId);
}
