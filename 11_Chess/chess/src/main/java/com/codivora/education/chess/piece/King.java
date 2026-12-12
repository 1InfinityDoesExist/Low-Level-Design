package com.codivora.education.chess.piece;

import com.codivora.education.chess.board.Board;
import com.codivora.education.chess.model.Color;
import com.codivora.education.chess.model.Position;

public final class King extends Piece {
  public King(Color color) {
    super(color);
  }

  @Override
  public boolean canMove(Position from, Position to, Board board) {
    int dr = Math.abs(from.row() - to.row());
    int dc = Math.abs(from.col() - to.col());
    return dr <= 1 && dc <= 1 && dr + dc > 0;
  }

  @Override
  public Piece copy() {
    King king = new King(color());
    king.setMoved(moved());
    return king;
  }

  @Override
  public char letter() {
    return 'K';
  }

  @Override
  public String name() {
    return "King";
  }
}
