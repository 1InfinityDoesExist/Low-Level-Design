package com.codivora.education.booking.exception;

public class PaymentDeclinedException extends RuntimeException {
  public PaymentDeclinedException(String reason) {
    super("payment declined: " + reason);
  }
}
