package com.codivora.education.chess.piece;

import com.codivora.education.chess.board.Board;
import com.codivora.education.chess.model.Color;
import com.codivora.education.chess.model.Position;
import java.util.Objects;

public abstract class Piece {
  private final Color color;
  private boolean moved;

  protected Piece(Color color) {
    this.color = Objects.requireNonNull(color, "color");
  }

  public Color color() {
    return color;
  }

  public boolean moved() {
    return moved;
  }

  public void setMoved(boolean moved) {
    this.moved = moved;
  }

  public boolean sliding() {
    return false;
  }

  public abstract boolean canMove(Position from, Position to, Board board);

  public abstract Piece copy();

  public abstract char letter();

  public abstract String name();

  @Override
  public String toString() {
    return color + " " + name();
  }
}
