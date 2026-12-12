package com.codivora.education.splitwise.service;

import com.codivora.education.splitwise.balance.BalanceSheet;
import com.codivora.education.splitwise.domain.Expense;
import com.codivora.education.splitwise.domain.Group;
import com.codivora.education.splitwise.money.Money;
import com.codivora.education.splitwise.split.SplitType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

final class GroupLedger {
  private final Group group;
  private final BalanceSheet balanceSheet = new BalanceSheet();
  private final List<Expense> log = new ArrayList<>();
  private final Map<String, Expense> byIdempotencyKey = new HashMap<>();
  private final Set<String> voided = new HashSet<>();
  private final ReentrantLock lock = new ReentrantLock();
  private int sequence = 0;

  GroupLedger(Group group) {
    this.group = group;
  }

  Group group() {
    return group;
  }

  RecordedExpense record(
      String paidBy,
      Money total,
      SplitType type,
      Map<String, Money> shares,
      String description,
      String idempotencyKey) {
    lock.lock();
    try {
      Expense existing = byIdempotencyKey.get(idempotencyKey);
      if (existing != null) {
        return new RecordedExpense(existing, false);
      }
      String id = group.id() + "-E" + (++sequence);
      Expense expense = new Expense(id, description, paidBy, total, type, shares, idempotencyKey);
      log.add(expense);
      byIdempotencyKey.put(idempotencyKey, expense);
      balanceSheet.applyExpense(paidBy, shares);
      return new RecordedExpense(expense, true);
    } finally {
      lock.unlock();
    }
  }

  Expense replace(
      String oldExpenseId,
      String paidBy,
      Money total,
      SplitType type,
      Map<String, Money> shares,
      String description,
      String idempotencyKey) {
    lock.lock();
    try {
      voided.add(oldExpenseId);
      String id = group.id() + "-E" + (++sequence);
      Expense replacement =
          new Expense(id, description, paidBy, total, type, shares, idempotencyKey);
      log.add(replacement);
      byIdempotencyKey.put(idempotencyKey, replacement);
      recompute();
      return replacement;
    } finally {
      lock.unlock();
    }
  }

  Map<String, Money> netBalances() {
    lock.lock();
    try {
      return balanceSheet.netBalances();
    } finally {
      lock.unlock();
    }
  }

  Money owes(String debtor, String creditor) {
    lock.lock();
    try {
      return balanceSheet.owes(debtor, creditor);
    } finally {
      lock.unlock();
    }
  }

  List<Expense> activeExpenses() {
    lock.lock();
    try {
      return log.stream()
          .filter(expense -> !voided.contains(expense.id()))
          .collect(Collectors.toList());
    } finally {
      lock.unlock();
    }
  }

  private void recompute() {
    balanceSheet.reset();
    log.stream()
        .filter(expense -> !voided.contains(expense.id()))
        .forEach(expense -> balanceSheet.applyExpense(expense.paidBy(), expense.shares()));
  }
}
