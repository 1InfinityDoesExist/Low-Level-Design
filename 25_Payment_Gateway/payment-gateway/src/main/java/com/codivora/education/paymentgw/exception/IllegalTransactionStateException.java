package com.codivora.education.paymentgw.exception;

import com.codivora.education.paymentgw.domain.TransactionState;

public class IllegalTransactionStateException extends RuntimeException {
  public IllegalTransactionStateException(
      String transactionId, TransactionState from, TransactionState to) {
    super("transaction " + transactionId + " cannot move " + from + " -> " + to);
  }
}
