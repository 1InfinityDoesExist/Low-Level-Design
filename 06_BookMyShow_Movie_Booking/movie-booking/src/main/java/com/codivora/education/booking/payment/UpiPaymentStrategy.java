package com.codivora.education.booking.payment;

import com.codivora.education.booking.domain.PaymentMode;
import java.math.BigDecimal;
import java.util.UUID;

public class UpiPaymentStrategy implements PaymentStrategy {
  @Override
  public PaymentMode mode() {
    return PaymentMode.UPI;
  }

  @Override
  public PaymentResult charge(String reference, BigDecimal amount) {
    return PaymentResult.approved("UPI-" + UUID.randomUUID());
  }

  @Override
  public void refund(String txnId, BigDecimal amount) {}
}
