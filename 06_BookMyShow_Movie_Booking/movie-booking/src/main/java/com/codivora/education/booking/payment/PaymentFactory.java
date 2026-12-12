package com.codivora.education.booking.payment;

import com.codivora.education.booking.domain.PaymentMode;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class PaymentFactory {
  private static final BigDecimal DEFAULT_WALLET_BALANCE = new BigDecimal("1000");

  public PaymentStrategy create(PaymentMode mode) {
    return switch (mode) {
      case CARD -> new CardPaymentStrategy();
      case UPI -> new UpiPaymentStrategy();
      case WALLET -> new WalletPaymentStrategy(DEFAULT_WALLET_BALANCE);
    };
  }
}
