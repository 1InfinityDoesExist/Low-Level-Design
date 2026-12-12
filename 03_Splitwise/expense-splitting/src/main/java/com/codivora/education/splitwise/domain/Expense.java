package com.codivora.education.splitwise.domain;

import com.codivora.education.splitwise.money.Money;
import com.codivora.education.splitwise.split.SplitType;
import java.util.Map;
import java.util.Objects;

public record Expense(
    String id,
    String description,
    String paidBy,
    Money total,
    SplitType splitType,
    Map<String, Money> shares,
    String idempotencyKey) {
  public Expense {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(description, "description");
    Objects.requireNonNull(paidBy, "paidBy");
    Objects.requireNonNull(total, "total");
    Objects.requireNonNull(splitType, "splitType");
    Objects.requireNonNull(shares, "shares");
    Objects.requireNonNull(idempotencyKey, "idempotencyKey");
    if (!total.isPositive()) {
      throw new IllegalArgumentException("expense total must be positive");
    }
    Money sum = shares.values().stream().reduce(Money.zero(), Money::plus);
    if (!sum.equals(total)) {
      throw new IllegalArgumentException("shares " + sum + " do not sum to the total " + total);
    }
    shares = Map.copyOf(shares);
  }
}
