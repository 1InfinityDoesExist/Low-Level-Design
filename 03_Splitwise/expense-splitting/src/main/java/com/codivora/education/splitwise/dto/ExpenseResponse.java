package com.codivora.education.splitwise.dto;

import com.codivora.education.splitwise.domain.Expense;
import java.util.LinkedHashMap;
import java.util.Map;

public record ExpenseResponse(
    String id,
    String description,
    String paidBy,
    String total,
    String splitType,
    Map<String, String> shares) {
  public static ExpenseResponse from(Expense expense) {
    Map<String, String> shares = new LinkedHashMap<>();
    expense.shares().forEach((user, amount) -> shares.put(user, amount.toString()));
    return new ExpenseResponse(
        expense.id(),
        expense.description(),
        expense.paidBy(),
        expense.total().toString(),
        expense.splitType().name(),
        shares);
  }
}
