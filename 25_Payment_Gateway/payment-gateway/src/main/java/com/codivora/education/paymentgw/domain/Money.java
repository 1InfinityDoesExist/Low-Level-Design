package com.codivora.education.paymentgw.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Money(BigDecimal amount) {
  public Money {
    if (amount == null) {
      throw new IllegalArgumentException("amount required");
    }
    if (amount.signum() < 0) {
      throw new IllegalArgumentException("amount must be non-negative");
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

  public Money minus(Money other) {
    return new Money(amount.subtract(other.amount));
  }

  public boolean isGreaterThan(Money other) {
    return amount.compareTo(other.amount) > 0;
  }

  @Override
  public String toString() {
    return "Rs " + amount;
  }
}
