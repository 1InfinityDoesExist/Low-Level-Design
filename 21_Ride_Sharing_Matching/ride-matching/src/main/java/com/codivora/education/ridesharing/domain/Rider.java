package com.codivora.education.ridesharing.domain;

public record Rider(String id, Location location) {
  public Rider {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("rider id required");
    }
    if (location == null) {
      throw new IllegalArgumentException("rider location required");
    }
  }
}
