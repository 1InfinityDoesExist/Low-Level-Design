package com.codivora.education.parkinglot.pricing;

import com.codivora.education.parkinglot.domain.Ticket;
import java.time.Duration;
import java.time.Instant;

final class BillableHours {
  private BillableHours() {}

  static long between(Ticket ticket, Instant exit, int graceMinutes) {
    if (exit.isBefore(ticket.entryTime())) {
      throw new IllegalArgumentException("exit time is before entry time");
    }
    Duration parked = Duration.between(ticket.entryTime(), exit);
    long chargeableMinutes = parked.toMinutes() - graceMinutes;
    if (chargeableMinutes <= 0) {
      return 0L;
    }
    return (chargeableMinutes + 59L) / 60L;
  }
}
