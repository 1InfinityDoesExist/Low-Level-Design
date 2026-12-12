package com.codivora.education.paymentgw.dto;

import com.codivora.education.paymentgw.domain.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record ChargeRequest(
    @NotBlank String idempotencyKey,
    @NotBlank String merchantId,
    @NotNull @Positive BigDecimal amount,
    @NotBlank String currency,
    @NotNull PaymentMethod method,
    @NotBlank String methodToken) {}
