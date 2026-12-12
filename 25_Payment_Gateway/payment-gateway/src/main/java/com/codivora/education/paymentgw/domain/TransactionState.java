package com.codivora.education.paymentgw.domain;

import java.util.Map;
import java.util.Set;

public enum TransactionState {
  INITIATED,
  PROCESSING,
  PENDING,
  AUTHORIZED,
  CAPTURED,
  FAILED,
  REFUNDED;

  private static final Map<TransactionState, Set<TransactionState>> LEGAL =
      Map.of(
          INITIATED, Set.of(PROCESSING, FAILED),
          PROCESSING, Set.of(AUTHORIZED, PENDING, FAILED),
          PENDING, Set.of(AUTHORIZED, CAPTURED, FAILED),
          AUTHORIZED, Set.of(CAPTURED, FAILED),
          CAPTURED, Set.of(REFUNDED));

  public boolean canTransitionTo(TransactionState next) {
    return LEGAL.getOrDefault(this, Set.of()).contains(next);
  }

  public boolean isTerminal() {
    return LEGAL.getOrDefault(this, Set.of()).isEmpty();
  }
}
