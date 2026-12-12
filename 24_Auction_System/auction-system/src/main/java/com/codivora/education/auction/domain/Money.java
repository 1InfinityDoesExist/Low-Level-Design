package com.codivora.education.auction.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Money(BigDecimal amount) {
  public Money {
    if (amount == null) {
      throw new IllegalArgumentException("amount required");
    }
    amount = amount.setScale(2, RoundingMode.HALF_UP);
  }

  public static Money ofRupees(long rupees) {
    return new Money(BigDecimal.valueOf(rupees));
  }

  public Money plus(Money other) {
    return new Money(amount.add(other.amount));
  }

  public boolean isAtLeast(Money other) {
    return amount.compareTo(other.amount) >= 0;
  }

  public boolean isGreaterThan(Money other) {
    return amount.compareTo(other.amount) > 0;
  }

  @Override
  public String toString() {
    return "Rs " + amount;
  }
}
