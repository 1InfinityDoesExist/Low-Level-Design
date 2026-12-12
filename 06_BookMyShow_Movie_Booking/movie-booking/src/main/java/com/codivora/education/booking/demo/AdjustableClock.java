package com.codivora.education.booking.demo;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

public final class AdjustableClock extends Clock {
  private volatile Instant instant;
  private final ZoneId zone;

  public AdjustableClock(Instant start, ZoneId zone) {
    this.instant = start;
    this.zone = zone;
  }

  public void advance(Duration amount) {
    instant = instant.plus(amount);
  }

  @Override
  public ZoneId getZone() {
    return zone;
  }

  @Override
  public Clock withZone(ZoneId newZone) {
    return new AdjustableClock(instant, newZone);
  }

  @Override
  public Instant instant() {
    return instant;
  }
}
