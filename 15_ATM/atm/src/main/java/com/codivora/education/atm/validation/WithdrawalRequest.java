package com.codivora.education.atm.validation;

import com.codivora.education.atm.cash.CashDispenser;
import com.codivora.education.atm.domain.Account;
import com.codivora.education.atm.domain.Money;
import java.util.Objects;

public record WithdrawalRequest(
    Account account, Money amount, Money dailyLimit, CashDispenser dispenser) {
  public WithdrawalRequest {
    Objects.requireNonNull(account, "account");
    Objects.requireNonNull(amount, "amount");
    Objects.requireNonNull(dailyLimit, "dailyLimit");
    Objects.requireNonNull(dispenser, "dispenser");
    if (!amount.isPositive()) {
      throw new IllegalArgumentException("withdrawal amount must be positive");
    }
  }
}
