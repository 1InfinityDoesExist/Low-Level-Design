package com.codivora.education.ridesharing.dispatch;

import com.codivora.education.ridesharing.domain.OfferOutcome;

public record OfferAttempt(String driverId, OfferOutcome outcome) {}
