package com.codivora.education.atm.transaction;

import com.codivora.education.atm.bank.BankService;
import com.codivora.education.atm.domain.Account;

public final class BalanceInquiryTransaction implements Transaction {
  private final BankService bank;
  private final Account account;

  public BalanceInquiryTransaction(BankService bank, Account account) {
    this.bank = bank;
    this.account = account;
  }

  @Override
  public TransactionResult execute() {
    return TransactionResult.balance(bank.balance(account));
  }
}
