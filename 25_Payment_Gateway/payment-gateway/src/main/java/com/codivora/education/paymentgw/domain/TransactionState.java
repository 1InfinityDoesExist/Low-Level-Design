package com.codivora.education.paymentgw.domain;

import java.util.EnumMap;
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
      new EnumMap<>(TransactionState.class);

  static {
    LEGAL.put(INITIATED, Set.of(PROCESSING, FAILED));
    LEGAL.put(PROCESSING, Set.of(AUTHORIZED, PENDING, FAILED));
    LEGAL.put(PENDING, Set.of(AUTHORIZED, CAPTURED, FAILED));
    LEGAL.put(AUTHORIZED, Set.of(CAPTURED, FAILED));
    LEGAL.put(CAPTURED, Set.of(REFUNDED));
  }

  public boolean canTransitionTo(TransactionState next) {
    return LEGAL.getOrDefault(this, Set.of()).contains(next);
  }

  public boolean isTerminal() {
    return LEGAL.getOrDefault(this, Set.of()).isEmpty();
  }
}
