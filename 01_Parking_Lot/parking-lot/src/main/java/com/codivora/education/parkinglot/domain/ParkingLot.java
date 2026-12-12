package com.codivora.education.parkinglot.domain;

import com.codivora.education.parkinglot.assignment.SpotAssignmentStrategy;
import com.codivora.education.parkinglot.exception.InvalidTicketException;
import com.codivora.education.parkinglot.exception.LotFullException;
import com.codivora.education.parkinglot.pricing.PricingStrategy;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class ParkingLot {
  private final List<ParkingFloor> floors;
  private final ParkingSpotManager manager;
  private final SpotAssignmentStrategy assigner;
  private final PricingStrategy pricing;
  private final ConcurrentMap<String, Ticket> activeTickets = new ConcurrentHashMap<>();
  private final ConcurrentMap<String, Receipt> settledReceipts = new ConcurrentHashMap<>();

  public ParkingLot(
      List<ParkingFloor> floors, SpotAssignmentStrategy assigner, PricingStrategy pricing) {
    this.floors = List.copyOf(floors);
    this.manager = new ParkingSpotManager(this.floors);
    this.assigner = assigner;
    this.pricing = pricing;
  }

  public Ticket park(Vehicle vehicle) {
    ParkingSpot spot =
        assigner
            .findAndReserve(vehicle, manager)
            .orElseThrow(() -> new LotFullException(vehicle.type()));
    Ticket ticket = Ticket.issue(vehicle, spot);
    activeTickets.put(ticket.id(), ticket);
    return ticket;
  }

  public Receipt unpark(Ticket ticket) {
    return unpark(ticket, Instant.now());
  }

  public Receipt unpark(Ticket ticket, Instant exit) {
    Receipt existing = settledReceipts.get(ticket.id());
    if (existing != null) {
      return existing;
    }
    if (!activeTickets.containsKey(ticket.id())) {
      throw new InvalidTicketException(ticket.id());
    }
    Money fee = pricing.fee(ticket, exit);
    ParkingSpot spot = ticket.spot();
    spot.release();
    manager.pushBack(spot);
    Duration parkedFor = Duration.between(ticket.entryTime(), exit);
    Receipt receipt = new Receipt(ticket.id(), spot.id(), fee, parkedFor);
    settledReceipts.put(ticket.id(), receipt);
    activeTickets.remove(ticket.id());
    return receipt;
  }

  public Optional<Ticket> findTicket(String ticketId) {
    return Optional.ofNullable(activeTickets.get(ticketId));
  }

  public int freeCount(SpotType type) {
    return manager.freeCount(type);
  }

  public List<ParkingFloor> floors() {
    return floors;
  }
}
