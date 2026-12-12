package com.codivora.education.hotel.dto;

public record AvailabilityView(
    String roomTypeId,
    String roomType,
    String checkIn,
    String checkOut,
    long nights,
    int availableUnits,
    String price) {}
