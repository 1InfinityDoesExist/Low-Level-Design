package com.codivora.education.paymentgw.webhook;

public record WebhookEvent(String eventId, String type, String transactionId) {}
