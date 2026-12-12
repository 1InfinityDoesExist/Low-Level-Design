package com.codivora.education.auction.domain;

public record Bidder(String id, String name) {
  public Bidder {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("bidder id required");
    }
  }
}
