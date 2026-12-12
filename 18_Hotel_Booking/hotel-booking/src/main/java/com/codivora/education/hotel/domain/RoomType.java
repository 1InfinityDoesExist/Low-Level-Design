package com.codivora.education.hotel.domain;

import java.util.Objects;

public record RoomType(
    String id, String name, int totalUnits, int overbookMargin, Money basePrice) {
  public RoomType {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(basePrice, "basePrice");
    if (totalUnits <= 0) {
      throw new IllegalArgumentException("totalUnits must be positive");
    }
    if (overbookMargin < 0) {
      throw new IllegalArgumentException("overbookMargin must not be negative");
    }
  }

  public int capacity() {
    return totalUnits + overbookMargin;
  }
}
