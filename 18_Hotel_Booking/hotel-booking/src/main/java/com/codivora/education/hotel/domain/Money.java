package com.codivora.education.hotel.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Money(BigDecimal amount, String currency) {
  private static final int SCALE = 2;

  public Money {
    Objects.requireNonNull(amount, "amount");
    Objects.requireNonNull(currency, "currency");
    if (currency.isBlank()) {
      throw new IllegalArgumentException("currency must not be blank");
    }
    amount = amount.setScale(SCALE, RoundingMode.HALF_EVEN);
  }

  public static Money zero() {
    return new Money(BigDecimal.ZERO, "INR");
  }

  public static Money of(long amount) {
    return new Money(BigDecimal.valueOf(amount), "INR");
  }

  public static Money of(String amount) {
    return new Money(new BigDecimal(amount), "INR");
  }

  public Money plus(Money other) {
    requireSameCurrency(other);
    return new Money(amount.add(other.amount), currency);
  }

  public Money times(long factor) {
    return new Money(amount.multiply(BigDecimal.valueOf(factor)), currency);
  }

  public Money multipliedBy(String factor) {
    return new Money(amount.multiply(new BigDecimal(factor)), currency);
  }

  public Money percent(String percent) {
    return new Money(
        amount.multiply(new BigDecimal(percent)).divide(BigDecimal.valueOf(100)), currency);
  }

  private void requireSameCurrency(Money other) {
    if (!currency.equals(other.currency)) {
      throw new IllegalArgumentException(
          "currency mismatch: " + currency + " vs " + other.currency);
    }
  }

  @Override
  public String toString() {
    return currency + " " + amount.toPlainString();
  }
}
