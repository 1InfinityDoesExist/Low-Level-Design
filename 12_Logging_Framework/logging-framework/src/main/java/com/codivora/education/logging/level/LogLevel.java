package com.codivora.education.logging.level;

public enum LogLevel {
  TRACE(0),
  DEBUG(1),
  INFO(2),
  WARN(3),
  ERROR(4);

  private final int rank;

  LogLevel(int rank) {
    this.rank = rank;
  }

  public int rank() {
    return rank;
  }

  public boolean allows(LogLevel messageLevel) {
    return messageLevel.rank >= this.rank;
  }
}
