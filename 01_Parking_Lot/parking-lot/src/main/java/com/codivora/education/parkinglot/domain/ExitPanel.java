package com.codivora.education.parkinglot.domain;

public final class ExitPanel {
  private final String id;
  private final ParkingLot lot;

  public ExitPanel(String id, ParkingLot lot) {
    this.id = id;
    this.lot = lot;
  }

  public Receipt scan(Ticket ticket) {
    return lot.unpark(ticket);
  }

  public String id() {
    return id;
  }
}
