package com.codivora.education.library.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Money(BigDecimal amount) implements Comparable<Money> {
  public Money {
    Objects.requireNonNull(amount, "amount");
    if (amount.scale() > 2) {
      throw new IllegalArgumentException("money supports at most 2 decimal places");
    }
  }

  public static final Money ZERO = rupees(0);

  public static Money rupees(long rupees) {
    return new Money(BigDecimal.valueOf(rupees).setScale(2, RoundingMode.UNNECESSARY));
  }

  public Money plus(Money other) {
    return new Money(amount.add(other.amount));
  }

  public boolean isPositive() {
    return amount.signum() > 0;
  }

  public boolean isGreaterThan(Money other) {
    return amount.compareTo(other.amount) > 0;
  }

  @Override
  public int compareTo(Money other) {
    return amount.compareTo(other.amount);
  }

  @Override
  public String toString() {
    return "INR " + amount.toPlainString();
  }
}
