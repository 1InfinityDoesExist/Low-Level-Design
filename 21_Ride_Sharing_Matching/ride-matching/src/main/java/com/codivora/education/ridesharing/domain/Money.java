package com.codivora.education.ridesharing.domain;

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

  public static Money of(BigDecimal value) {
    return new Money(value);
  }

  public Money plus(Money other) {
    return new Money(amount.add(other.amount));
  }

  public Money times(double factor) {
    return new Money(amount.multiply(BigDecimal.valueOf(factor)));
  }

  @Override
  public String toString() {
    return "Rs " + amount;
  }
}
