package com.codivora.education.elevator.domain;

public final class HallCall extends Request {
  private final Direction direction;
  private int ageTicks;

  public HallCall(int floor, Direction direction) {
    super(floor);
    if (direction == Direction.IDLE) {
      throw new IllegalArgumentException("a hall call must be UP or DOWN");
    }
    this.direction = direction;
  }

  public Direction direction() {
    return direction;
  }

  public int ageTicks() {
    return ageTicks;
  }

  public void age() {
    ageTicks++;
  }

  @Override
  public String toString() {
    return "HallCall(" + floor() + "," + direction + ")";
  }
}
