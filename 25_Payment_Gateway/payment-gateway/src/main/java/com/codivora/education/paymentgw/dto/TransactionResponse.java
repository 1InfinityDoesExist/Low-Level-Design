package com.codivora.education.paymentgw.dto;

import com.codivora.education.paymentgw.domain.Transaction;

public record TransactionResponse(
    String id,
    String state,
    String amount,
    String method,
    String provider,
    String providerRef,
    int attempts,
    String refunded,
    String failureReason) {
  public static TransactionResponse from(Transaction txn) {
    return new TransactionResponse(
        txn.id(),
        txn.state().name(),
        txn.amount().toString(),
        txn.request().method().name(),
        txn.providerName().orElse(null),
        txn.providerRef().orElse(null),
        txn.attempts(),
        txn.refunded().toString(),
        txn.failureReason().orElse(null));
  }
}
