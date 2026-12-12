package com.codivora.education.atm.machine;

import com.codivora.education.atm.domain.Card;
import com.codivora.education.atm.domain.Money;
import com.codivora.education.atm.domain.OperationType;
import com.codivora.education.atm.exception.InvalidActionException;
import com.codivora.education.atm.transaction.TransactionResult;

abstract class AbstractAtmState implements ATMState {
  protected final Atm atm;
  private final String name;

  protected AbstractAtmState(Atm atm, String name) {
    this.atm = atm;
    this.name = name;
  }

  @Override
  public String name() {
    return name;
  }

  @Override
  public void insertCard(Card card) {
    throw reject("insert card");
  }

  @Override
  public void enterPin(String pin) {
    throw reject("enter PIN");
  }

  @Override
  public void selectOperation(OperationType operation) {
    throw reject("select an operation");
  }

  @Override
  public TransactionResult withdraw(Money amount) {
    throw reject("withdraw");
  }

  @Override
  public TransactionResult deposit(Money amount) {
    throw reject("deposit");
  }

  @Override
  public Money checkBalance() {
    throw reject("check balance");
  }

  @Override
  public void cancel() {
    atm.ejectCard();
    atm.setState(new IdleState(atm));
  }

  private InvalidActionException reject(String action) {
    return new InvalidActionException("cannot " + action + " while " + name);
  }
}
