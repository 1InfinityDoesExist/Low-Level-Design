package com.codivora.education.atm.transaction;

import com.codivora.education.atm.domain.Denomination;
import com.codivora.education.atm.domain.Money;
import com.codivora.education.atm.domain.OperationType;
import java.util.Map;

public record TransactionResult(
    OperationType type,
    boolean success,
    String message,
    Money balance,
    Map<Denomination, Integer> dispensed) {

  public static TransactionResult withdrawal(
      Money amount, Money balance, Map<Denomination, Integer> plan) {
    return new TransactionResult(
        OperationType.WITHDRAW,
        true,
        "dispensed " + amount + " as " + plan + ", balance " + balance,
        balance,
        Map.copyOf(plan));
  }

  public static TransactionResult deposit(Money amount, Money balance) {
    return new TransactionResult(
        OperationType.DEPOSIT,
        true,
        "credited " + amount + ", balance " + balance,
        balance,
        Map.of());
  }

  public static TransactionResult balance(Money balance) {
    return new TransactionResult(
        OperationType.BALANCE_INQUIRY, true, "balance " + balance, balance, Map.of());
  }
}
