package com.codivora.education.vendingmachine.domain;

import java.util.Objects;

public final class Slot {
  private final String code;
  private final Product product;
  private int quantity;

  public Slot(String code, Product product, int quantity) {
    if (code == null || code.isBlank()) {
      throw new IllegalArgumentException("slot code required");
    }
    this.code = code;
    this.product = Objects.requireNonNull(product, "product");
    if (quantity < 0) {
      throw new IllegalArgumentException("quantity cannot be negative");
    }
    this.quantity = quantity;
  }

  public String code() {
    return code;
  }

  public Product product() {
    return product;
  }

  public int quantity() {
    return quantity;
  }

  public boolean inStock() {
    return quantity > 0;
  }

  public synchronized boolean tryDecrement() {
    if (quantity <= 0) {
      return false;
    }
    quantity--;
    return true;
  }

  public synchronized void refill(int units) {
    if (units <= 0) {
      throw new IllegalArgumentException("refill units must be positive");
    }
    quantity += units;
  }
}
