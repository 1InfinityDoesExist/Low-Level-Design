package com.codivora.education.paymentgw.ledger;

import com.codivora.education.paymentgw.domain.LedgerEntry;
import com.codivora.education.paymentgw.domain.Money;
import com.codivora.education.paymentgw.domain.TransactionState;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class Ledger {
  private final List<LedgerEntry> entries = new CopyOnWriteArrayList<>();

  public void record(
      String transactionId,
      TransactionState from,
      TransactionState to,
      Money amount,
      String detail) {
    entries.add(new LedgerEntry(transactionId, from, to, amount, detail, Instant.now()));
  }

  public List<LedgerEntry> entriesFor(String transactionId) {
    return entries.stream().filter(entry -> entry.transactionId().equals(transactionId)).toList();
  }

  public List<LedgerEntry> all() {
    return List.copyOf(entries);
  }
}
