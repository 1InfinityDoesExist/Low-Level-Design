package com.codivora.education.paymentgw.routing;

import com.codivora.education.paymentgw.domain.PaymentMethod;
import com.codivora.education.paymentgw.provider.PaymentProvider;
import java.util.List;

public final class ProcessorRouter {
  private final List<PaymentProvider> providers;

  public ProcessorRouter(List<PaymentProvider> providers) {
    this.providers = List.copyOf(providers);
  }

  public List<PaymentProvider> route(PaymentMethod method) {
    return providers.stream()
        .filter(provider -> provider.supports(method) && provider.isHealthy())
        .toList();
  }

  public PaymentProvider provider(String name) {
    return providers.stream()
        .filter(provider -> provider.name().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("no provider " + name));
  }
}
