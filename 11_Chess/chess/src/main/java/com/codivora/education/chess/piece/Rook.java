package com.codivora.education.chess.piece;

import com.codivora.education.chess.board.Board;
import com.codivora.education.chess.model.Color;
import com.codivora.education.chess.model.Position;

public final class Rook extends Piece {
  public Rook(Color color) {
    super(color);
  }

  @Override
  public boolean sliding() {
    return true;
  }

  @Override
  public boolean canMove(Position from, Position to, Board board) {
    return (from.row() == to.row()) ^ (from.col() == to.col());
  }

  @Override
  public Piece copy() {
    Rook rook = new Rook(color());
    rook.setMoved(moved());
    return rook;
  }

  @Override
  public char letter() {
    return 'R';
  }

  @Override
  public String name() {
    return "Rook";
  }
}
