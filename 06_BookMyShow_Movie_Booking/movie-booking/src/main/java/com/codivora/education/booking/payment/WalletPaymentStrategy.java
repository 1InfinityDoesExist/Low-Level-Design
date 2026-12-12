package com.codivora.education.booking.payment;

import com.codivora.education.booking.domain.PaymentMode;
import java.math.BigDecimal;
import java.util.UUID;

public class WalletPaymentStrategy implements PaymentStrategy {
  private final BigDecimal balance;

  public WalletPaymentStrategy(BigDecimal balance) {
    this.balance = balance;
  }

  @Override
  public PaymentMode mode() {
    return PaymentMode.WALLET;
  }

  @Override
  public PaymentResult charge(String reference, BigDecimal amount) {
    if (amount.compareTo(balance) > 0) {
      return PaymentResult.declined("insufficient wallet balance");
    }
    return PaymentResult.approved("WALLET-" + UUID.randomUUID());
  }

  @Override
  public void refund(String txnId, BigDecimal amount) {}
}
