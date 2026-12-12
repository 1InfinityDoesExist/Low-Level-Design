package com.codivora.education.parkinglot.domain;

import java.util.Objects;

public record Money(long minorUnits, String currency) {
  public Money {
    Objects.requireNonNull(currency, "currency");
    if (currency.isBlank()) {
      throw new IllegalArgumentException("currency must not be blank");
    }
  }

  public static Money zero() {
    return new Money(0L, "INR");
  }

  public static Money ofRupees(long rupees) {
    return new Money(rupees * 100L, "INR");
  }

  public Money plus(Money other) {
    requireSameCurrency(other);
    return new Money(minorUnits + other.minorUnits, currency);
  }

  public Money times(long factor) {
    return new Money(minorUnits * factor, currency);
  }

  public Money surcharge(long percent) {
    return new Money(minorUnits + minorUnits * percent / 100L, currency);
  }

  private void requireSameCurrency(Money other) {
    if (!currency.equals(other.currency)) {
      throw new IllegalArgumentException("currency mismatch");
    }
  }

  @Override
  public String toString() {
    long major = minorUnits / 100L;
    long minor = Math.abs(minorUnits % 100L);
    return currency + " " + major + "." + String.format("%02d", minor);
  }
}
