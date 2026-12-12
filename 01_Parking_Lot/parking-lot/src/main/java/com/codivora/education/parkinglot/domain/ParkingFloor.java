package com.codivora.education.parkinglot.domain;

import com.codivora.education.parkinglot.observer.DisplayBoard;
import java.util.ArrayList;
import java.util.List;

public final class ParkingFloor {
  private final String id;
  private final List<ParkingSpot> spots = new ArrayList<>();
  private final DisplayBoard displayBoard = new DisplayBoard();

  public ParkingFloor(String id) {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("floor id must not be blank");
    }
    this.id = id;
  }

  public ParkingFloor addSpot(ParkingSpot spot) {
    spots.add(spot);
    spot.addObserver(displayBoard);
    displayBoard.register(spot.type());
    return this;
  }

  public String id() {
    return id;
  }

  public List<ParkingSpot> spots() {
    return List.copyOf(spots);
  }

  public DisplayBoard displayBoard() {
    return displayBoard;
  }
}
