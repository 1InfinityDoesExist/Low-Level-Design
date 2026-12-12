package com.codivora.education.elevator.domain;

public abstract class Request {
  private final int floor;

  protected Request(int floor) {
    if (floor < 0) {
      throw new IllegalArgumentException("floor must not be negative");
    }
    this.floor = floor;
  }

  public int floor() {
    return floor;
  }
}
