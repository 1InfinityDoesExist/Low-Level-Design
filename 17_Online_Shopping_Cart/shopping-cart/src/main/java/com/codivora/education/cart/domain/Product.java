package com.codivora.education.cart.domain;

import java.util.Objects;

public record Product(String id, String name, String category, Money currentPrice) {
  public Product {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(category, "category");
    Objects.requireNonNull(currentPrice, "currentPrice");
  }
}
