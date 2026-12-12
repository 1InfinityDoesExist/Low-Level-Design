package com.codivora.education.chess.model;

public enum Color {
  WHITE,
  BLACK;

  public Color opponent() {
    return this == WHITE ? BLACK : WHITE;
  }
}
