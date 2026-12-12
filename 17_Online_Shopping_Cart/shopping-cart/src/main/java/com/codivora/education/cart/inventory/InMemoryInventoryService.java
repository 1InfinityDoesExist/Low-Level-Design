package com.codivora.education.cart.inventory;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Service;

@Service
public class InMemoryInventoryService implements InventoryService {
  private final ConcurrentHashMap<String, AtomicInteger> stock = new ConcurrentHashMap<>();

  @Override
  public int available(String productId) {
    AtomicInteger level = stock.get(productId);
    return level == null ? 0 : level.get();
  }

  @Override
  public boolean tryClaim(String productId, int quantity) {
    AtomicInteger level = stock.get(productId);
    if (level == null || quantity <= 0) {
      return false;
    }
    while (true) {
      int current = level.get();
      if (current < quantity) {
        return false;
      }
      if (level.compareAndSet(current, current - quantity)) {
        return true;
      }
    }
  }

  @Override
  public void release(String productId, int quantity) {
    stock.computeIfAbsent(productId, key -> new AtomicInteger()).addAndGet(quantity);
  }

  @Override
  public void restock(String productId, int quantity) {
    stock.computeIfAbsent(productId, key -> new AtomicInteger()).set(quantity);
  }
}
