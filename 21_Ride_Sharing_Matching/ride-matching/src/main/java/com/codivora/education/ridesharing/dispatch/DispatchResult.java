package com.codivora.education.ridesharing.dispatch;

import com.codivora.education.ridesharing.domain.Driver;
import java.util.List;
import java.util.Optional;

public record DispatchResult(Optional<Driver> assigned, List<OfferAttempt> attempts) {}
