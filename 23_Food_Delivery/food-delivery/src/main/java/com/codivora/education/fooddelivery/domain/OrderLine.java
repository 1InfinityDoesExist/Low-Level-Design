package com.codivora.education.fooddelivery.domain;

public record OrderLine(String itemId, String name, Money unitPrice, int quantity) {
  public OrderLine {
    if (quantity <= 0) {
      throw new IllegalArgumentException("quantity must be positive");
    }
  }

  public Money lineTotal() {
    return unitPrice.times(quantity);
  }
}
