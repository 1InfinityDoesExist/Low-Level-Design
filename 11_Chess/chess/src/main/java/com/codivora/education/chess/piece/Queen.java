package com.codivora.education.chess.piece;

import com.codivora.education.chess.board.Board;
import com.codivora.education.chess.model.Color;
import com.codivora.education.chess.model.Position;

public final class Queen extends Piece {
  public Queen(Color color) {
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
    boolean straight = (from.row() == to.row()) ^ (from.col() == to.col());
    boolean diagonal = dr == dc && dr != 0;
    return straight || diagonal;
  }

  @Override
  public Piece copy() {
    Queen queen = new Queen(color());
    queen.setMoved(moved());
    return queen;
  }

  @Override
  public char letter() {
    return 'Q';
  }

  @Override
  public String name() {
    return "Queen";
  }
}
