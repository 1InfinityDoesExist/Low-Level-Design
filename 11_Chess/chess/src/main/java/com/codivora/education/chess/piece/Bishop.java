package com.codivora.education.chess.piece;

import com.codivora.education.chess.board.Board;
import com.codivora.education.chess.model.Color;
import com.codivora.education.chess.model.Position;

public final class Bishop extends Piece {
  public Bishop(Color color) {
    super(color);
  }

  @Override
  public boolean sliding() {
    return true;
  }

  @Override
  public boolean canMove(Position from, Position to, Board board) {
    int dr = Math.abs(from.row() - to.row());
    int dc = Math.abs(from.col() - to.col());
    return dr == dc && dr != 0;
  }

  @Override
  public Piece copy() {
    Bishop bishop = new Bishop(color());
    bishop.setMoved(moved());
    return bishop;
  }

  @Override
  public char letter() {
    return 'B';
  }

  @Override
  public String name() {
    return "Bishop";
  }
}
