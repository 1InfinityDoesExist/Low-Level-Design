package com.codivora.education.booking.payment;

import com.codivora.education.booking.domain.PaymentMode;
import java.math.BigDecimal;

public interface PaymentStrategy {
  PaymentMode mode();

  PaymentResult charge(String reference, BigDecimal amount);

  void refund(String txnId, BigDecimal amount);
}
