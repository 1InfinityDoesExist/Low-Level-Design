package com.codivora.education.meeting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record BookRoomRequest(
    @NotBlank String organizer, @NotNull LocalDateTime start, @NotNull LocalDateTime end) {}
