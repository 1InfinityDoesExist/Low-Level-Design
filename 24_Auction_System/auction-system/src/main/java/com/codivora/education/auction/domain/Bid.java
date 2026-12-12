package com.codivora.education.auction.domain;

import java.time.Instant;

public record Bid(Bidder bidder, Money amount, Instant timestamp) {
  public static final Bidder HOUSE = new Bidder("__house__", "House");

  public Bid {
    if (bidder == null) {
      throw new IllegalArgumentException("bidder required");
    }
    if (amount == null) {
      throw new IllegalArgumentException("amount required");
    }
    if (timestamp == null) {
      throw new IllegalArgumentException("timestamp required");
    }
  }

  public static Bid floor(Money startPrice) {
    return new Bid(HOUSE, startPrice, Instant.EPOCH);
  }

  public boolean isReal() {
    return !bidder.equals(HOUSE);
  }
}
