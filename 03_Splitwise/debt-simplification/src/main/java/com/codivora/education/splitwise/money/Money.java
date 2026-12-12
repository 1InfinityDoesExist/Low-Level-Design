package com.codivora.education.splitwise.money;

import java.math.BigDecimal;
import java.util.Objects;

public record Money(BigDecimal paise) {
  public Money {
    Objects.requireNonNull(paise, "paise");
    if (paise.scale() != 0) {
      throw new IllegalArgumentException("money must be whole paise, got scale " + paise.scale());
    }
  }

  public static Money ofPaise(long paise) {
    return new Money(BigDecimal.valueOf(paise));
  }

  public static Money ofRupees(long rupees) {
    return ofPaise(rupees * 100L);
  }

  public static Money zero() {
    return ofPaise(0L);
  }

  public Money plus(Money other) {
    return new Money(paise.add(other.paise));
  }

  public Money minus(Money other) {
    return new Money(paise.subtract(other.paise));
  }

  public Money negate() {
    return new Money(paise.negate());
  }

  public Money abs() {
    return new Money(paise.abs());
  }

  public Money min(Money other) {
    return paise.compareTo(other.paise) <= 0 ? this : other;
  }

  public boolean isZero() {
    return paise.signum() == 0;
  }

  public boolean isPositive() {
    return paise.signum() > 0;
  }

  public boolean isNegative() {
    return paise.signum() < 0;
  }

  public long asPaise() {
    return paise.longValueExact();
  }

  @Override
  public String toString() {
    return "INR " + paise.movePointLeft(2).toPlainString();
  }
}
