package com.codivora.education.paymentgw.provider;

import com.codivora.education.paymentgw.domain.Money;
import com.codivora.education.paymentgw.domain.PaymentMethod;

public interface PaymentProvider {
  String name();

  boolean supports(PaymentMethod method);

  boolean isHealthy();

  ProviderResponse authorize(ProviderRequest request);

  ProviderResponse capture(String providerRef, Money amount);

  ProviderResponse refund(String providerRef, Money amount);

  ProviderResponse status(String idempotencyKey);
}
