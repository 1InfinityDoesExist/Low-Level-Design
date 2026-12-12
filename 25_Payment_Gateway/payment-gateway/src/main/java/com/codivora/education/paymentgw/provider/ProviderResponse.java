package com.codivora.education.paymentgw.provider;

public record ProviderResponse(ProviderOutcome outcome, String providerRef, String message) {
  public static ProviderResponse approved(String providerRef) {
    return new ProviderResponse(ProviderOutcome.APPROVED, providerRef, "approved");
  }

  public static ProviderResponse declined(String message) {
    return new ProviderResponse(ProviderOutcome.DECLINED, null, message);
  }

  public static ProviderResponse error(String message) {
    return new ProviderResponse(ProviderOutcome.ERROR, null, message);
  }
}
