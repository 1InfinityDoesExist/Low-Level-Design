package com.codivora.education.cart.domain;

import java.util.Objects;

public final class CartItem {
  private final String productId;
  private final String name;
  private final String category;
  private final Money unitPriceAtAdd;
  private int quantity;

  public CartItem(
      String productId, String name, String category, Money unitPriceAtAdd, int quantity) {
    this.productId = Objects.requireNonNull(productId, "productId");
    this.name = Objects.requireNonNull(name, "name");
    this.category = Objects.requireNonNull(category, "category");
    this.unitPriceAtAdd = Objects.requireNonNull(unitPriceAtAdd, "unitPriceAtAdd");
    if (quantity <= 0) {
      throw new IllegalArgumentException("quantity must be positive");
    }
    this.quantity = quantity;
  }

  public String productId() {
    return productId;
  }

  public String name() {
    return name;
  }

  public String category() {
    return category;
  }

  public Money unitPriceAtAdd() {
    return unitPriceAtAdd;
  }

  public int quantity() {
    return quantity;
  }

  public void setQuantity(int quantity) {
    if (quantity <= 0) {
      throw new IllegalArgumentException("quantity must be positive");
    }
    this.quantity = quantity;
  }

  public Money lineTotal() {
    return unitPriceAtAdd.times(quantity);
  }
}
