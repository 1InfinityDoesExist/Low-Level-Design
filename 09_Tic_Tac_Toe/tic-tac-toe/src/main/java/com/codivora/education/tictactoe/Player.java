package com.codivora.education.tictactoe;

public record Player(String name, Symbol symbol) {
  public Player {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("player name is required");
    }
    if (symbol != Symbol.X && symbol != Symbol.O) {
      throw new IllegalArgumentException("player symbol must be X or O");
    }
  }
}
