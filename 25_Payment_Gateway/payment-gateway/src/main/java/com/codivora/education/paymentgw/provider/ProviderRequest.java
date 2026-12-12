package com.codivora.education.paymentgw.provider;

import com.codivora.education.paymentgw.domain.Money;
import com.codivora.education.paymentgw.domain.PaymentMethod;

public record ProviderRequest(
    String idempotencyKey,
    Money amount,
    String currency,
    PaymentMethod method,
    String methodToken) {}
