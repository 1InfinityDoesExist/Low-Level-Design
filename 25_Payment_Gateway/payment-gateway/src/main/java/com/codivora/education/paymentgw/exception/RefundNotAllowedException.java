package com.codivora.education.paymentgw.exception;

public class RefundNotAllowedException extends RuntimeException {
  public RefundNotAllowedException(String message) {
    super(message);
  }
}
