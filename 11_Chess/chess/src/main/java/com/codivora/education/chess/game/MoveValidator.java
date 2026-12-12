package com.codivora.education.chess.game;

import com.codivora.education.chess.board.Board;
import com.codivora.education.chess.board.PlacedPiece;
import com.codivora.education.chess.model.Color;
import com.codivora.education.chess.model.GameStatus;
import com.codivora.education.chess.model.Position;
import com.codivora.education.chess.move.Move;
import com.codivora.education.chess.move.MoveHistory;
import com.codivora.education.chess.piece.King;
import com.codivora.education.chess.piece.Pawn;
import com.codivora.education.chess.piece.Piece;
import com.codivora.education.chess.piece.PieceFactory;
import com.codivora.education.chess.piece.Rook;

public final class MoveValidator {
  public ValidationResult validate(
      Board board, Position from, Position to, Color turn, MoveHistory history) {
    if (from.equals(to)) {
      return ValidationResult.reject("origin and destination are the same square");
    }
    Piece piece = board.pieceAt(from);
    if (piece == null) {
      return ValidationResult.reject("no piece on " + from);
    }
    if (piece.color() != turn) {
      return ValidationResult.reject("the piece on " + from + " is not " + turn + "'s");
    }
    Piece target = board.pieceAt(to);
    if (target != null && target.color() == turn) {
      return ValidationResult.reject("cannot capture your own " + target.name());
    }
    Move candidate = buildCandidate(board, from, to, piece, target, turn, history);
    if (candidate == null) {
      return ValidationResult.reject(
          "illegal move shape or blocked path for " + turn + " " + piece.name());
    }
    if (leavesKingInCheck(board, candidate, turn)) {
      return ValidationResult.reject("move leaves the " + turn + " king in check");
    }
    return ValidationResult.accept(candidate);
  }

  private Move buildCandidate(
      Board board,
      Position from,
      Position to,
      Piece piece,
      Piece target,
      Color turn,
      MoveHistory history) {
    if (piece instanceof King && from.row() == to.row() && Math.abs(to.col() - from.col()) == 2) {
      return buildCastle(board, from, to, piece, turn);
    }
    if (piece instanceof Pawn && isEnPassant(board, from, to, turn, history)) {
      return buildEnPassant(board, from, to, piece, history);
    }
    if (!piece.canMove(from, to, board)) {
      return null;
    }
    if (piece.sliding() && !board.isPathClear(from, to)) {
      return null;
    }
    if (piece instanceof Pawn && to.row() == promotionRow(turn)) {
      return Move.promotion(from, to, piece, target, PieceFactory.promoted(turn));
    }
    if (piece instanceof Pawn && Math.abs(to.row() - from.row()) == 2) {
      return Move.doublePush(from, to, piece);
    }
    return Move.normal(from, to, piece, target);
  }

  private Move buildCastle(Board board, Position from, Position to, Piece king, Color turn) {
    if (king.moved() || isInCheck(turn, board)) {
      return null;
    }
    int row = from.row();
    boolean kingside = to.col() > from.col();
    Position rookFrom = new Position(row, kingside ? 7 : 0);
    Piece rook = board.pieceAt(rookFrom);
    if (!(rook instanceof Rook) || rook.color() != turn || rook.moved()) {
      return null;
    }
    if (!board.isPathClear(from, rookFrom)) {
      return null;
    }
    Position passing = new Position(row, kingside ? 5 : 3);
    if (isSquareAttacked(passing, turn.opponent(), board)
        || isSquareAttacked(to, turn.opponent(), board)) {
      return null;
    }
    return Move.castle(from, to, king, rookFrom, passing, rook);
  }

  private boolean isEnPassant(
      Board board, Position from, Position to, Color turn, MoveHistory history) {
    Move last = history.last();
    if (last == null || !last.doublePush()) {
      return false;
    }
    Position enemyPawn = last.to();
    if (enemyPawn.row() != from.row() || enemyPawn.col() != to.col()) {
      return false;
    }
    if (!board.isEmpty(to)) {
      return false;
    }
    int dir = turn == Color.WHITE ? 1 : -1;
    return to.row() == from.row() + dir && Math.abs(to.col() - from.col()) == 1;
  }

  private Move buildEnPassant(
      Board board, Position from, Position to, Piece pawn, MoveHistory history) {
    Position capturedAt = history.last().to();
    Piece captured = board.pieceAt(capturedAt);
    return Move.enPassant(from, to, pawn, captured, capturedAt);
  }

  private boolean leavesKingInCheck(Board board, Move move, Color turn) {
    Board simulated = board.copy();
    move.simulateOn(simulated);
    return isInCheck(turn, simulated);
  }

  public boolean isInCheck(Color color, Board board) {
    return isSquareAttacked(board.findKing(color), color.opponent(), board);
  }

  public boolean isSquareAttacked(Position square, Color byColor, Board board) {
    return board.piecesOf(byColor).stream()
        .anyMatch(placed -> attacks(placed.piece(), placed.position(), square, board));
  }

  private boolean attacks(Piece piece, Position from, Position square, Board board) {
    if (piece instanceof Pawn pawn) {
      return square.row() == from.row() + pawn.direction()
          && Math.abs(square.col() - from.col()) == 1;
    }
    if (!piece.canMove(from, square, board)) {
      return false;
    }
    return !piece.sliding() || board.isPathClear(from, square);
  }

  public GameStatus statusFor(Color color, Board board, MoveHistory history) {
    boolean inCheck = isInCheck(color, board);
    boolean anyLegal = hasLegalMove(color, board, history);
    if (inCheck) {
      return anyLegal ? GameStatus.CHECK : GameStatus.CHECKMATE;
    }
    return anyLegal ? GameStatus.ACTIVE : GameStatus.STALEMATE;
  }

  private boolean hasLegalMove(Color color, Board board, MoveHistory history) {
    for (PlacedPiece placed : board.piecesOf(color)) {
      for (int row = 0; row < Board.SIZE; row++) {
        for (int col = 0; col < Board.SIZE; col++) {
          Position to = new Position(row, col);
          if (placed.position().equals(to)) {
            continue;
          }
          if (validate(board, placed.position(), to, color, history).legal()) {
            return true;
          }
        }
      }
    }
    return false;
  }

  private int promotionRow(Color turn) {
    return turn == Color.WHITE ? 7 : 0;
  }
}
