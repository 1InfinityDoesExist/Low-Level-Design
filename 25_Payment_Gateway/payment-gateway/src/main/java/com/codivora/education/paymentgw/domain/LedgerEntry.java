package com.codivora.education.paymentgw.domain;

import java.time.Instant;

public record LedgerEntry(
    String transactionId,
    TransactionState from,
    TransactionState to,
    Money amount,
    String detail,
    Instant at) {}
