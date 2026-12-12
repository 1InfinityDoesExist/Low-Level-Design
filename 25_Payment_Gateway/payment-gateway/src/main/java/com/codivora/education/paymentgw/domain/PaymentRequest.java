package com.codivora.education.paymentgw.domain;

public record PaymentRequest(
    String idempotencyKey,
    String merchantId,
    Money amount,
    String currency,
    PaymentMethod method,
    String methodToken) {
  public PaymentRequest {
    if (idempotencyKey == null || idempotencyKey.isBlank()) {
      throw new IllegalArgumentException("idempotency key required (client-generated)");
    }
    if (amount == null) {
      throw new IllegalArgumentException("amount required");
    }
    if (method == null) {
      throw new IllegalArgumentException("payment method required");
    }
  }
}
