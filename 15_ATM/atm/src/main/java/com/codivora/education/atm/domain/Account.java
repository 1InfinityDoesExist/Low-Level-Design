package com.codivora.education.atm.domain;

import java.util.Objects;

public final class Account {
  private final String accountNumber;
  private final String pin;
  private Money balance;
  private Money dailyWithdrawn = Money.ZERO;

  public Account(String accountNumber, String pin, Money openingBalance) {
    this.accountNumber = Objects.requireNonNull(accountNumber, "accountNumber");
    this.pin = Objects.requireNonNull(pin, "pin");
    this.balance = Objects.requireNonNull(openingBalance, "openingBalance");
    if (balance.amount().signum() < 0) {
      throw new IllegalArgumentException("opening balance must not be negative");
    }
  }

  public String accountNumber() {
    return accountNumber;
  }

  public boolean matchesPin(String candidate) {
    return pin.equals(candidate);
  }

  public synchronized Money balance() {
    return balance;
  }

  public synchronized boolean debit(Money amount) {
    if (balance.isLessThan(amount)) {
      return false;
    }
    balance = balance.minus(amount);
    return true;
  }

  public synchronized void credit(Money amount) {
    balance = balance.plus(amount);
  }

  public synchronized Money dailyWithdrawn() {
    return dailyWithdrawn;
  }

  public synchronized void addDailyWithdrawn(Money amount) {
    dailyWithdrawn = dailyWithdrawn.plus(amount);
  }
}
