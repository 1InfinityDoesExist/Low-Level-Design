package com.codivora.education.atm.transaction;

import com.codivora.education.atm.bank.BankService;
import com.codivora.education.atm.domain.Account;
import com.codivora.education.atm.domain.Money;

public final class DepositTransaction implements Transaction {
  private final BankService bank;
  private final Account account;
  private final Money amount;
  private final String txId;

  public DepositTransaction(BankService bank, Account account, Money amount, String txId) {
    this.bank = bank;
    this.account = account;
    this.amount = amount;
    this.txId = txId;
  }

  @Override
  public TransactionResult execute() {
    bank.credit(account, amount, txId);
    return TransactionResult.deposit(amount, bank.balance(account));
  }
}
