package com.codivora.education.atm.transaction;

import com.codivora.education.atm.bank.BankService;
import com.codivora.education.atm.cash.CashDispenser;
import com.codivora.education.atm.domain.Account;
import com.codivora.education.atm.domain.Denomination;
import com.codivora.education.atm.domain.Money;
import com.codivora.education.atm.exception.DispenseJamException;
import com.codivora.education.atm.exception.InsufficientFundsException;
import java.util.Map;

public final class WithdrawTransaction implements Transaction {
  private final BankService bank;
  private final CashDispenser dispenser;
  private final Account account;
  private final Money amount;
  private final String txId;

  public WithdrawTransaction(
      BankService bank, CashDispenser dispenser, Account account, Money amount, String txId) {
    this.bank = bank;
    this.dispenser = dispenser;
    this.account = account;
    this.amount = amount;
    this.txId = txId;
  }

  @Override
  public TransactionResult execute() {
    if (!bank.debit(account, amount, txId)) {
      throw new InsufficientFundsException("conditional debit failed (funds changed under us)");
    }
    try {
      Map<Denomination, Integer> plan = dispenser.dispense(amount);
      return TransactionResult.withdrawal(amount, bank.balance(account), plan);
    } catch (DispenseJamException jam) {
      bank.credit(account, amount, txId);
      throw jam;
    }
  }
}
