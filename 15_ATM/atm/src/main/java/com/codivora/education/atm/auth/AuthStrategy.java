package com.codivora.education.atm.auth;

import com.codivora.education.atm.bank.BankService;
import com.codivora.education.atm.domain.Card;

public interface AuthStrategy {
  boolean authenticate(BankService bank, Card card, String secret);
}
