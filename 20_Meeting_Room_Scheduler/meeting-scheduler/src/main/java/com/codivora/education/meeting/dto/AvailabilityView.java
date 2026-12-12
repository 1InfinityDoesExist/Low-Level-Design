package com.codivora.education.meeting.dto;

import com.codivora.education.meeting.domain.Feature;
import java.util.List;
import java.util.Set;

public record AvailabilityView(
    String start, String end, int capacity, Set<Feature> features, List<String> availableRoomIds) {}
