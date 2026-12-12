package com.codivora.education.parkinglot.pricing;

import com.codivora.education.parkinglot.domain.Money;
import com.codivora.education.parkinglot.domain.Ticket;
import java.time.Instant;

public interface PricingStrategy {
  Money fee(Ticket ticket, Instant exit);
}
