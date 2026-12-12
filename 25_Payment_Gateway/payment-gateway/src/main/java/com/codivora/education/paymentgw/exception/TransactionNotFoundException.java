package com.codivora.education.paymentgw.exception;

public class TransactionNotFoundException extends RuntimeException {
  public TransactionNotFoundException(String transactionId) {
    super("no transaction " + transactionId);
  }
}
