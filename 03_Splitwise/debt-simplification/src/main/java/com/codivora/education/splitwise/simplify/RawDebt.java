package com.codivora.education.splitwise.simplify;

import com.codivora.education.splitwise.money.Money;
import java.util.Objects;

public record RawDebt(String from, String to, Money amount) {
  public RawDebt {
    Objects.requireNonNull(from, "from");
    Objects.requireNonNull(to, "to");
    Objects.requireNonNull(amount, "amount");
    if (!amount.isPositive()) {
      throw new IllegalArgumentException("debt amount must be positive");
    }
  }
}
