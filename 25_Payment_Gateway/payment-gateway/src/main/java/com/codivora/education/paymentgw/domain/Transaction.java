package com.codivora.education.paymentgw.domain;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

public final class Transaction {
  private final String id;
  private final PaymentRequest request;
  private final AtomicReference<TransactionState> state;
  private volatile String providerName;
  private volatile String providerRef;
  private volatile String failureReason;
  private volatile int attempts;
  private volatile Money refunded;

  public Transaction(String id, PaymentRequest request) {
    this.id = id;
    this.request = request;
    this.state = new AtomicReference<>(TransactionState.INITIATED);
    this.refunded = new Money(java.math.BigDecimal.ZERO);
  }

  public String id() {
    return id;
  }

  public PaymentRequest request() {
    return request;
  }

  public Money amount() {
    return request.amount();
  }

  public TransactionState state() {
    return state.get();
  }

  public Optional<String> providerName() {
    return Optional.ofNullable(providerName);
  }

  public Optional<String> providerRef() {
    return Optional.ofNullable(providerRef);
  }

  public Optional<String> failureReason() {
    return Optional.ofNullable(failureReason);
  }

  public int attempts() {
    return attempts;
  }

  public Money refunded() {
    return refunded;
  }

  public void recordProvider(String name, String ref) {
    this.providerName = name;
    this.providerRef = ref;
  }

  public void recordAttempts(int value) {
    this.attempts = value;
  }

  public void recordFailure(String reason) {
    this.failureReason = reason;
  }

  public void addRefund(Money value) {
    this.refunded = refunded.plus(value);
  }

  public boolean transitionTo(TransactionState next) {
    while (true) {
      TransactionState current = state.get();
      if (!current.canTransitionTo(next)) {
        return false;
      }
      if (state.compareAndSet(current, next)) {
        return true;
      }
    }
  }
}
