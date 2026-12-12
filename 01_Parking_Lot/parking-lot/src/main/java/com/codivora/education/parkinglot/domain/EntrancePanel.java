package com.codivora.education.parkinglot.domain;

public final class EntrancePanel {
  private final String id;
  private final ParkingLot lot;

  public EntrancePanel(String id, ParkingLot lot) {
    this.id = id;
    this.lot = lot;
  }

  public Ticket pressGetTicket(Vehicle vehicle) {
    return lot.park(vehicle);
  }

  public String id() {
    return id;
  }
}
