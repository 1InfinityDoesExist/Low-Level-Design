package com.codivora.education.notification.dto;

public record DeadLetterResponse(
    String eventType, String userId, String channel, String status, String detail) {}
