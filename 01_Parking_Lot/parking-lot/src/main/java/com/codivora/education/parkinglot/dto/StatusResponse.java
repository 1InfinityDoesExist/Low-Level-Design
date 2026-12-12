package com.codivora.education.parkinglot.dto;

import java.util.Map;

public record StatusResponse(Map<String, Integer> freeSpotsByType) {}
