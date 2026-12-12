package com.codivora.education.fooddelivery.domain;

public record Customer(String id, String name, Location location) {
  public Customer {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("customer id required");
    }
    if (location == null) {
      throw new IllegalArgumentException("customer location required");
    }
  }
}
