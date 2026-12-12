package com.codivora.education.parkinglot.domain;

public abstract class Payment {
  private final Money amount;

  protected Payment(Money amount) {
    if (amount.minorUnits() < 0) {
      throw new IllegalArgumentException("amount must not be negative");
    }
    this.amount = amount;
  }

  public Money amount() {
    return amount;
  }

  public abstract String pay();
}
