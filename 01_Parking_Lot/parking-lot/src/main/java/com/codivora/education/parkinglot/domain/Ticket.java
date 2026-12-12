package com.codivora.education.parkinglot.domain;

import java.time.Instant;
import java.util.UUID;

public record Ticket(String id, Vehicle vehicle, ParkingSpot spot, Instant entryTime) {
  public static Ticket issue(Vehicle vehicle, ParkingSpot spot) {
    return new Ticket(UUID.randomUUID().toString().substring(0, 8), vehicle, spot, Instant.now());
  }

  public static Ticket issueAt(Vehicle vehicle, ParkingSpot spot, Instant entryTime) {
    return new Ticket(UUID.randomUUID().toString().substring(0, 8), vehicle, spot, entryTime);
  }
}
