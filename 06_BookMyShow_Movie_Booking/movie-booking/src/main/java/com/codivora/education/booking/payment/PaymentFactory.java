package com.codivora.education.booking.payment;

import com.codivora.education.booking.domain.PaymentMode;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;

@Component
public class PaymentFactory {
  private static final BigDecimal DEFAULT_WALLET_BALANCE = new BigDecimal("1000");

  private static final Map<PaymentMode, Supplier<PaymentStrategy>> CREATORS =
      new EnumMap<>(PaymentMode.class);

  static {
    CREATORS.put(PaymentMode.CARD, CardPaymentStrategy::new);
    CREATORS.put(PaymentMode.UPI, UpiPaymentStrategy::new);
    CREATORS.put(PaymentMode.WALLET, () -> new WalletPaymentStrategy(DEFAULT_WALLET_BALANCE));
  }

  public PaymentStrategy create(PaymentMode mode) {
    return CREATORS.get(mode).get();
  }
}
