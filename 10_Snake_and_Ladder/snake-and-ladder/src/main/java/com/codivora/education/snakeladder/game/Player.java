package com.codivora.education.snakeladder.game;

public final class Player {
  private final String name;
  private int position;

  public Player(String name) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("player name must not be blank");
    }
    this.name = name;
    this.position = 0;
  }

  public String name() {
    return name;
  }

  public int position() {
    return position;
  }

  public void moveTo(int cell) {
    if (cell < 0) {
      throw new IllegalArgumentException("position cannot be negative");
    }
    this.position = cell;
  }
}
