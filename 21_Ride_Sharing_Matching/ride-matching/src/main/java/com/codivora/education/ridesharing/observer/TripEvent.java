package com.codivora.education.ridesharing.observer;

import com.codivora.education.ridesharing.domain.TripState;

public record TripEvent(String tripId, TripState state, String detail) {}
