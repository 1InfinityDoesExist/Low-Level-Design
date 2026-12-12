package com.codivora.education.chess.model;

public record Position(int row, int col) {
  public Position {
    if (row < 0 || row > 7 || col < 0 || col > 7) {
      throw new IllegalArgumentException("position off the board: row=" + row + " col=" + col);
    }
  }

  public static Position of(String algebraic) {
    if (algebraic == null || algebraic.length() != 2) {
      throw new IllegalArgumentException("expected algebraic like 'e2', got: " + algebraic);
    }
    int col = algebraic.charAt(0) - 'a';
    int row = algebraic.charAt(1) - '1';
    return new Position(row, col);
  }

  @Override
  public String toString() {
    return String.valueOf((char) ('a' + col)) + (char) ('1' + row);
  }
}
