package com.codivora.education.atm.machine;

import com.codivora.education.atm.auth.AuthStrategy;
import com.codivora.education.atm.bank.BankService;
import com.codivora.education.atm.cash.CashDispenser;
import com.codivora.education.atm.domain.Account;
import com.codivora.education.atm.domain.Card;
import com.codivora.education.atm.domain.Money;
import com.codivora.education.atm.domain.OperationType;
import com.codivora.education.atm.hardware.Screen;
import com.codivora.education.atm.transaction.TransactionFactory;
import com.codivora.education.atm.transaction.TransactionResult;
import com.codivora.education.atm.validation.WithdrawalHandler;
import java.util.concurrent.atomic.AtomicLong;

public final class Atm {
  private final BankService bank;
  private final CashDispenser dispenser;
  private final Screen screen;
  private final AuthStrategy auth;
  private final TransactionFactory txFactory;
  private final WithdrawalHandler validationChain;
  private final Money dailyLimit;
  private final AtomicLong txCounter = new AtomicLong();
  private ATMState state;
  private Card currentCard;
  private Account currentAccount;
  private int pinAttempts;

  public Atm(
      BankService bank,
      CashDispenser dispenser,
      Screen screen,
      AuthStrategy auth,
      Money dailyLimit) {
    this.bank = bank;
    this.dispenser = dispenser;
    this.screen = screen;
    this.auth = auth;
    this.dailyLimit = dailyLimit;
    this.txFactory = new TransactionFactory(bank, dispenser);
    this.validationChain = WithdrawalHandler.defaultChain();
    this.state = new IdleState(this);
  }

  public void insertCard(Card card) {
    state.insertCard(card);
  }

  public void enterPin(String pin) {
    state.enterPin(pin);
  }

  public void selectOperation(OperationType operation) {
    state.selectOperation(operation);
  }

  public TransactionResult withdraw(Money amount) {
    return state.withdraw(amount);
  }

  public TransactionResult deposit(Money amount) {
    return state.deposit(amount);
  }

  public Money checkBalance() {
    return state.checkBalance();
  }

  public void cancel() {
    state.cancel();
  }

  public String stateName() {
    return state.name();
  }

  void setState(ATMState next) {
    this.state = next;
  }

  BankService bank() {
    return bank;
  }

  CashDispenser dispenser() {
    return dispenser;
  }

  Screen screen() {
    return screen;
  }

  AuthStrategy auth() {
    return auth;
  }

  TransactionFactory txFactory() {
    return txFactory;
  }

  WithdrawalHandler validationChain() {
    return validationChain;
  }

  Money dailyLimit() {
    return dailyLimit;
  }

  Card currentCard() {
    return currentCard;
  }

  Account currentAccount() {
    return currentAccount;
  }

  void startSession(Card card, Account account) {
    this.currentCard = card;
    this.currentAccount = account;
    this.pinAttempts = 0;
  }

  int recordFailedPin() {
    return ++pinAttempts;
  }

  void addWithdrawn(Money amount) {
    currentAccount.addDailyWithdrawn(amount);
  }

  void ejectCard() {
    screen.show("card ejected");
    this.currentCard = null;
    this.currentAccount = null;
  }

  void retainCard() {
    this.currentCard = null;
    this.currentAccount = null;
  }

  String nextTxId() {
    return "tx-" + txCounter.incrementAndGet();
  }
}
