package com.codivora.education.notification.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record EventRequest(
    @NotBlank String eventType,
    @NotBlank String userId,
    String name,
    String email,
    String phone,
    String deviceToken,
    Map<String, Object> payload) {}
