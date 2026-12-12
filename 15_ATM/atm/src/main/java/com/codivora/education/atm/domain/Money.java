package com.codivora.education.atm.domain;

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

  public static Money of(BigDecimal value) {
    return new Money(value.setScale(2, RoundingMode.HALF_UP));
  }

  public Money plus(Money other) {
    return new Money(amount.add(other.amount));
  }

  public Money minus(Money other) {
    return new Money(amount.subtract(other.amount));
  }

  public boolean isPositive() {
    return amount.signum() > 0;
  }

  public boolean isLessThan(Money other) {
    return amount.compareTo(other.amount) < 0;
  }

  public boolean isGreaterThan(Money other) {
    return amount.compareTo(other.amount) > 0;
  }

  public boolean isWholeRupees() {
    return amount.stripTrailingZeros().scale() <= 0;
  }

  public int wholeRupees() {
    if (!isWholeRupees()) {
      throw new IllegalArgumentException("amount is not a whole number of rupees: " + this);
    }
    return amount.toBigInteger().intValueExact();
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
