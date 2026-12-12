package com.codivora.education.atm.bank;

import com.codivora.education.atm.domain.Account;
import com.codivora.education.atm.domain.Card;
import com.codivora.education.atm.domain.Money;
import com.codivora.education.atm.exception.AtmException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryBankService implements BankService {
  private final Map<String, Account> accounts = new ConcurrentHashMap<>();
  private final Set<String> appliedLedgerEntries = ConcurrentHashMap.newKeySet();

  public void register(Account account) {
    accounts.put(account.accountNumber(), account);
  }

  @Override
  public Account accountFor(Card card) {
    Account account = accounts.get(card.accountNumber());
    if (account == null) {
      throw new AtmException("card not recognised by bank");
    }
    return account;
  }

  @Override
  public boolean verifyPin(Card card, String pin) {
    return accountFor(card).matchesPin(pin);
  }

  @Override
  public Money balance(Account account) {
    return account.balance();
  }

  @Override
  public boolean debit(Account account, Money amount, String txId) {
    String entry = "D:" + txId;
    if (appliedLedgerEntries.contains(entry)) {
      return true;
    }
    boolean ok = account.debit(amount);
    if (ok) {
      appliedLedgerEntries.add(entry);
    }
    return ok;
  }

  @Override
  public void credit(Account account, Money amount, String txId) {
    String entry = "C:" + txId;
    if (!appliedLedgerEntries.add(entry)) {
      return;
    }
    account.credit(amount);
  }
}
