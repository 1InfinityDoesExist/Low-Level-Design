package com.codivora.education.chess.piece;

import com.codivora.education.chess.board.Board;
import com.codivora.education.chess.model.Color;
import com.codivora.education.chess.model.Position;

public final class Pawn extends Piece {
  public Pawn(Color color) {
    super(color);
  }

  public int direction() {
    return color() == Color.WHITE ? 1 : -1;
  }

  public int startRow() {
    return color() == Color.WHITE ? 1 : 6;
  }

  @Override
  public boolean canMove(Position from, Position to, Board board) {
    int dir = direction();
    int dr = to.row() - from.row();
    int dc = to.col() - from.col();
    boolean forwardOne = dc == 0 && dr == dir && board.isEmpty(to);
    boolean forwardTwo =
        dc == 0
            && dr == 2 * dir
            && from.row() == startRow()
            && board.isEmpty(to)
            && board.isEmpty(new Position(from.row() + dir, from.col()));
    Piece target = board.pieceAt(to);
    boolean capture = Math.abs(dc) == 1 && dr == dir && target != null && target.color() != color();
    return forwardOne || forwardTwo || capture;
  }

  @Override
  public Piece copy() {
    Pawn pawn = new Pawn(color());
    pawn.setMoved(moved());
    return pawn;
  }

  @Override
  public char letter() {
    return 'P';
  }

  @Override
  public String name() {
    return "Pawn";
  }
}
