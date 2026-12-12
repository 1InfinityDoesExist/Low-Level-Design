package com.codivora.education.snakeladder.game;

public record MoveCommand(String player, int from, int roll, int to) {
  public MoveCommand {
    if (player == null || player.isBlank()) {
      throw new IllegalArgumentException("player must not be blank");
    }
  }
}
