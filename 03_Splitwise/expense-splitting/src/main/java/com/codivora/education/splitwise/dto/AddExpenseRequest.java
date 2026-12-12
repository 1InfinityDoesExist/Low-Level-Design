package com.codivora.education.splitwise.dto;

import com.codivora.education.splitwise.money.Money;
import com.codivora.education.splitwise.service.ExpenseCommand;
import com.codivora.education.splitwise.split.SplitInput;
import com.codivora.education.splitwise.split.SplitType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record AddExpenseRequest(
    @NotBlank String idempotencyKey,
    @NotBlank String description,
    @NotBlank String paidBy,
    @NotNull @Positive Long amountPaise,
    @NotNull SplitType splitType,
    @NotEmpty List<@NotBlank String> participants,
    List<Long> parts) {
  public ExpenseCommand toCommand() {
    List<Long> safeParts = parts == null ? List.of() : parts;
    SplitInput split = SplitInput.of(splitType, participants, safeParts);
    return new ExpenseCommand(
        idempotencyKey, description, paidBy, Money.ofPaise(amountPaise), split);
  }
}
