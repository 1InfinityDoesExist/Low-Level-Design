package com.codivora.education.splitwise.service;

import com.codivora.education.splitwise.money.Money;
import com.codivora.education.splitwise.split.SplitInput;
import java.util.Objects;

public record ExpenseCommand(
    String idempotencyKey, String description, String paidBy, Money total, SplitInput split) {
  public ExpenseCommand {
    Objects.requireNonNull(idempotencyKey, "idempotencyKey");
    Objects.requireNonNull(description, "description");
    Objects.requireNonNull(paidBy, "paidBy");
    Objects.requireNonNull(total, "total");
    Objects.requireNonNull(split, "split");
  }
}
