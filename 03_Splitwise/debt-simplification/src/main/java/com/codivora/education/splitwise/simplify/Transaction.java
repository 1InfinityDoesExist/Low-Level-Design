package com.codivora.education.splitwise.simplify;

import com.codivora.education.splitwise.money.Money;
import java.util.Objects;

public record Transaction(String from, String to, Money amount) {
  public Transaction {
    Objects.requireNonNull(from, "from");
    Objects.requireNonNull(to, "to");
    Objects.requireNonNull(amount, "amount");
    if (!amount.isPositive()) {
      throw new IllegalArgumentException("settle-up amount must be positive");
    }
    if (from.equals(to)) {
      throw new IllegalArgumentException("a party cannot pay itself");
    }
  }

  @Override
  public String toString() {
    return from + " pays " + to + " " + amount;
  }
}
