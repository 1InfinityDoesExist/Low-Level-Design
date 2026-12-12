package com.codivora.education.notification.domain;

public enum Priority {
  HIGH(0),
  MEDIUM(1),
  LOW(2);

  private final int lane;

  Priority(int lane) {
    this.lane = lane;
  }

  public int lane() {
    return lane;
  }
}
