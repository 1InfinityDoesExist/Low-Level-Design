package com.codivora.education.atm.transaction;

import com.codivora.education.atm.bank.BankService;
import com.codivora.education.atm.cash.CashDispenser;
import com.codivora.education.atm.domain.Account;
import com.codivora.education.atm.domain.Money;

public final class TransactionFactory {
  private final BankService bank;
  private final CashDispenser dispenser;

  public TransactionFactory(BankService bank, CashDispenser dispenser) {
    this.bank = bank;
    this.dispenser = dispenser;
  }

  public WithdrawTransaction withdrawal(Account account, Money amount, String txId) {
    return new WithdrawTransaction(bank, dispenser, account, amount, txId);
  }

  public Transaction deposit(Account account, Money amount, String txId) {
    return new DepositTransaction(bank, account, amount, txId);
  }

  public Transaction balanceInquiry(Account account) {
    return new BalanceInquiryTransaction(bank, account);
  }
}
