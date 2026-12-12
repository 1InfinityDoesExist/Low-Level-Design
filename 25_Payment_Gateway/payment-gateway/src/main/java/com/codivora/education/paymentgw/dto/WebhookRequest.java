package com.codivora.education.paymentgw.dto;

import jakarta.validation.constraints.NotBlank;

public record WebhookRequest(
    @NotBlank String eventId, @NotBlank String type, @NotBlank String transactionId) {}
