package com.codivora.education.parkinglot.domain;

import java.time.Duration;

public record Receipt(String ticketId, String spotId, Money fee, Duration parkedFor) {}
