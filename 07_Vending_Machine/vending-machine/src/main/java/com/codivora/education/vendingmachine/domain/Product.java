package com.codivora.education.vendingmachine.domain;

import java.util.Objects;

public record Product(String name, Money price) {
  public Product {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("product name required");
    }
    Objects.requireNonNull(price, "price");
  }
}
