package com.codivora.education.ridesharing.service;

import com.codivora.education.ridesharing.dispatch.OfferAttempt;
import com.codivora.education.ridesharing.domain.Trip;
import java.util.List;
import java.util.Optional;

public record MatchOutcome(Optional<Trip> trip, int candidates, List<OfferAttempt> attempts) {}
