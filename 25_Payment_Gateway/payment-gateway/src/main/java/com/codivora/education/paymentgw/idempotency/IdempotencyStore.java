package com.codivora.education.paymentgw.idempotency;

import com.codivora.education.paymentgw.domain.Transaction;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class IdempotencyStore {
  private final Set<String> reserved = ConcurrentHashMap.newKeySet();
  private final Map<String, Transaction> results = new ConcurrentHashMap<>();

  public boolean tryInsert(String key) {
    return reserved.add(key);
  }

  public void saveResult(String key, Transaction transaction) {
    results.put(key, transaction);
  }

  public Optional<Transaction> storedResult(String key) {
    return Optional.ofNullable(results.get(key));
  }
}
