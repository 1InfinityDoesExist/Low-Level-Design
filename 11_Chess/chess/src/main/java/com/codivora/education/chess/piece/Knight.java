package com.codivora.education.chess.piece;

import com.codivora.education.chess.board.Board;
import com.codivora.education.chess.model.Color;
import com.codivora.education.chess.model.Position;

public final class Knight extends Piece {
  public Knight(Color color) {
    super(color);
  }

  @Override
  public boolean canMove(Position from, Position to, Board board) {
    int dr = Math.abs(from.row() - to.row());
    int dc = Math.abs(from.col() - to.col());
    return (dr == 2 && dc == 1) || (dr == 1 && dc == 2);
  }

  @Override
  public Piece copy() {
    Knight knight = new Knight(color());
    knight.setMoved(moved());
    return knight;
  }

  @Override
  public char letter() {
    return 'N';
  }

  @Override
  public String name() {
    return "Knight";
  }
}
