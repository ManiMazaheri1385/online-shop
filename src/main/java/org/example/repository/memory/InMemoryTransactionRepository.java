package org.example.repository.memory;

import org.example.repository.TransactionRepository;

import java.util.HashSet;
import java.util.Set;

public class InMemoryTransactionRepository implements TransactionRepository {
  private final Set<String> recordedTransactions = new HashSet<>();

  @Override
  public boolean contains(String transactionId) {
    return recordedTransactions.contains(transactionId);
  }

  @Override
  public void record(String transactionId) {
    recordedTransactions.add(transactionId);
  }
}
