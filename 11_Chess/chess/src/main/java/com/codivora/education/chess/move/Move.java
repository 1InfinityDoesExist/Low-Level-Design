package com.codivora.education.chess.move;

import com.codivora.education.chess.board.Board;
import com.codivora.education.chess.model.Position;
import com.codivora.education.chess.piece.Piece;

public final class Move {
  private final Position from;
  private final Position to;
  private final Piece moved;
  private final Piece captured;
  private final Position capturedPosition;
  private final Piece promoted;
  private final Piece rook;
  private final Position rookFrom;
  private final Position rookTo;
  private final boolean doublePush;
  private final boolean enPassant;
  private final boolean wasFirstMove;
  private final boolean rookWasFirstMove;

  private Move(
      Position from,
      Position to,
      Piece moved,
      Piece captured,
      Position capturedPosition,
      Piece promoted,
      Piece rook,
      Position rookFrom,
      Position rookTo,
      boolean doublePush,
      boolean enPassant) {
    this.from = from;
    this.to = to;
    this.moved = moved;
    this.captured = captured;
    this.capturedPosition = capturedPosition;
    this.promoted = promoted;
    this.rook = rook;
    this.rookFrom = rookFrom;
    this.rookTo = rookTo;
    this.doublePush = doublePush;
    this.enPassant = enPassant;
    this.wasFirstMove = !moved.moved();
    this.rookWasFirstMove = rook != null && !rook.moved();
  }

  public static Move normal(Position from, Position to, Piece moved, Piece captured) {
    Position capturedAt = captured == null ? null : to;
    return new Move(from, to, moved, captured, capturedAt, null, null, null, null, false, false);
  }

  public static Move doublePush(Position from, Position to, Piece moved) {
    return new Move(from, to, moved, null, null, null, null, null, null, true, false);
  }

  public static Move enPassant(
      Position from, Position to, Piece moved, Piece captured, Position capturedPosition) {
    return new Move(
        from, to, moved, captured, capturedPosition, null, null, null, null, false, true);
  }

  public static Move promotion(
      Position from, Position to, Piece moved, Piece captured, Piece promoted) {
    Position capturedAt = captured == null ? null : to;
    return new Move(
        from, to, moved, captured, capturedAt, promoted, null, null, null, false, false);
  }

  public static Move castle(
      Position from, Position to, Piece king, Position rookFrom, Position rookTo, Piece rook) {
    return new Move(from, to, king, null, null, null, rook, rookFrom, rookTo, false, false);
  }

  public void execute(Board board) {
    board.remove(from);
    if (captured != null) {
      board.remove(capturedPosition);
    }
    board.place(to, promoted != null ? promoted : moved);
    moved.setMoved(true);
    if (rook != null) {
      board.remove(rookFrom);
      board.place(rookTo, rook);
      rook.setMoved(true);
    }
  }

  public void undo(Board board) {
    board.remove(to);
    board.place(from, moved);
    if (wasFirstMove) {
      moved.setMoved(false);
    }
    if (captured != null) {
      board.place(capturedPosition, captured);
    }
    if (rook != null) {
      board.remove(rookTo);
      board.place(rookFrom, rook);
      if (rookWasFirstMove) {
        rook.setMoved(false);
      }
    }
  }

  public void simulateOn(Board board) {
    Piece mover = board.pieceAt(from);
    board.remove(from);
    if (capturedPosition != null) {
      board.remove(capturedPosition);
    }
    board.place(to, promoted != null ? promoted.copy() : mover);
    if (rookFrom != null) {
      Piece movingRook = board.pieceAt(rookFrom);
      board.remove(rookFrom);
      board.place(rookTo, movingRook);
    }
  }

  public Position from() {
    return from;
  }

  public Position to() {
    return to;
  }

  public Piece moved() {
    return moved;
  }

  public Piece captured() {
    return captured;
  }

  public boolean doublePush() {
    return doublePush;
  }

  public boolean enPassant() {
    return enPassant;
  }

  public boolean isCastle() {
    return rookFrom != null;
  }

  public String notation() {
    if (isCastle()) {
      return moved.color() + (to.col() > from.col() ? " O-O" : " O-O-O");
    }
    StringBuilder sb = new StringBuilder();
    sb.append(moved.color()).append(' ').append(moved.name()).append(' ').append(from);
    sb.append(captured != null ? "x" : "-").append(to);
    if (promoted != null) {
      sb.append("=").append(promoted.name());
    }
    if (enPassant) {
      sb.append(" e.p.");
    }
    return sb.toString();
  }
}
