package com.codivora.education.parkinglot.dto;

public record UnparkResponse(String ticketId, String spotId, String fee, long parkedMinutes) {}
