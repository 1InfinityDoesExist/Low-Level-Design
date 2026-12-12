package com.codivora.education.library.domain;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class Account {
  private final int borrowLimit;
  private final Money fineBlockThreshold;
  private final Set<String> activeLoanIds = ConcurrentHashMap.newKeySet();
  private Money finesOwed = Money.ZERO;

  public Account(int borrowLimit, Money fineBlockThreshold) {
    if (borrowLimit < 1) {
      throw new IllegalArgumentException("borrowLimit must be >= 1");
    }
    this.borrowLimit = borrowLimit;
    this.fineBlockThreshold = fineBlockThreshold;
  }

  public synchronized Money finesOwed() {
    return finesOwed;
  }

  public int activeLoans() {
    return activeLoanIds.size();
  }

  public synchronized boolean canBorrow() {
    return activeLoanIds.size() < borrowLimit && !finesOwed.isGreaterThan(fineBlockThreshold);
  }

  public synchronized String borrowBlockReason() {
    if (activeLoanIds.size() >= borrowLimit) {
      return "at borrow limit " + borrowLimit;
    }
    if (finesOwed.isGreaterThan(fineBlockThreshold)) {
      return "unpaid fines " + finesOwed + " over threshold " + fineBlockThreshold;
    }
    return "ok";
  }

  public void addLoan(String loanId) {
    activeLoanIds.add(loanId);
  }

  public void removeLoan(String loanId) {
    activeLoanIds.remove(loanId);
  }

  public synchronized void addFine(Money amount) {
    finesOwed = finesOwed.plus(amount);
  }

  public synchronized Money payAll() {
    Money paid = finesOwed;
    finesOwed = Money.ZERO;
    return paid;
  }
}
