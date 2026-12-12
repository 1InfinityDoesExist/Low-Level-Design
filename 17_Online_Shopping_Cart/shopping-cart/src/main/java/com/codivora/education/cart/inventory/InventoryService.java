package com.codivora.education.cart.inventory;

public interface InventoryService {
  int available(String productId);

  boolean tryClaim(String productId, int quantity);

  void release(String productId, int quantity);

  void restock(String productId, int quantity);
}
