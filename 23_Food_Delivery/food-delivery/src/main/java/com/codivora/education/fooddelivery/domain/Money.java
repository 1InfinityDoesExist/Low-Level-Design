package com.codivora.education.fooddelivery.domain;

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

  public static Money zero() {
    return new Money(BigDecimal.ZERO);
  }

  public Money plus(Money other) {
    return new Money(amount.add(other.amount));
  }

  public Money times(int quantity) {
    return new Money(amount.multiply(BigDecimal.valueOf(quantity)));
  }

  public Money scale(double factor) {
    return new Money(amount.multiply(BigDecimal.valueOf(factor)));
  }

  public Money percent(double rate) {
    return new Money(amount.multiply(BigDecimal.valueOf(rate / 100.0)));
  }

  @Override
  public String toString() {
    return "Rs " + amount;
  }
}
