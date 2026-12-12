package com.codivora.education.atm.bank;

import com.codivora.education.atm.domain.Account;
import com.codivora.education.atm.domain.Card;
import com.codivora.education.atm.domain.Money;

public interface BankService {
  Account accountFor(Card card);

  boolean verifyPin(Card card, String pin);

  Money balance(Account account);

  boolean debit(Account account, Money amount, String txId);

  void credit(Account account, Money amount, String txId);
}
