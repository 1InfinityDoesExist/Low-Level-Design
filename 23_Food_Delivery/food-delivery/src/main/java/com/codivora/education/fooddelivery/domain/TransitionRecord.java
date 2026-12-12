package com.codivora.education.fooddelivery.domain;

import java.time.Instant;

public record TransitionRecord(OrderState from, OrderState to, String actor, Instant at) {}
