package com.codivora.education.parkinglot.pricing;

import com.codivora.education.parkinglot.domain.Money;
import com.codivora.education.parkinglot.domain.Ticket;
import java.time.Instant;

public final class LostTicketPricing implements PricingStrategy {
  private final Money flatMaxFee;

  public LostTicketPricing(Money flatMaxFee) {
    this.flatMaxFee = flatMaxFee;
  }

  @Override
  public Money fee(Ticket ticket, Instant exit) {
    return flatMaxFee;
  }
}
