package com.codivora.education.atm.auth;

import com.codivora.education.atm.bank.BankService;
import com.codivora.education.atm.domain.Card;

public final class PinAuthStrategy implements AuthStrategy {
  @Override
  public boolean authenticate(BankService bank, Card card, String secret) {
    return bank.verifyPin(card, secret);
  }
}
