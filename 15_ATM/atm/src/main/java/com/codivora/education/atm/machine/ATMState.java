package com.codivora.education.atm.machine;

import com.codivora.education.atm.domain.Card;
import com.codivora.education.atm.domain.Money;
import com.codivora.education.atm.domain.OperationType;
import com.codivora.education.atm.transaction.TransactionResult;

public interface ATMState {
  void insertCard(Card card);

  void enterPin(String pin);

  void selectOperation(OperationType operation);

  TransactionResult withdraw(Money amount);

  TransactionResult deposit(Money amount);

  Money checkBalance();

  void cancel();

  String name();
}
