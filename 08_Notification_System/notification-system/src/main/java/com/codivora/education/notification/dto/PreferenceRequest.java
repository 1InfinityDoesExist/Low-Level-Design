package com.codivora.education.notification.dto;

import com.codivora.education.notification.domain.ChannelType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Set;

public record PreferenceRequest(
    @NotBlank String userId, @NotNull Set<ChannelType> enabledChannels) {}
