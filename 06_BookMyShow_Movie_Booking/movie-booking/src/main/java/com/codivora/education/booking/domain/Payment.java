package com.codivora.education.booking.domain;

import java.math.BigDecimal;

public record Payment(
    String id,
    String bookingId,
    BigDecimal amount,
    PaymentMode mode,
    PaymentStatus status,
    String txnId) {
  public Payment {
    if (amount == null || amount.signum() < 0) {
      throw new IllegalArgumentException("payment amount must not be negative");
    }
  }
}
