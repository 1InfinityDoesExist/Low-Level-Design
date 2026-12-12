package com.codivora.education.meeting.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record MinRoomsRequest(@NotEmpty @Valid List<IntervalRequest> intervals) {}
