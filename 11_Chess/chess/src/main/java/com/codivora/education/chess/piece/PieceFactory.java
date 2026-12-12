package com.codivora.education.chess.piece;

import com.codivora.education.chess.board.Board;
import com.codivora.education.chess.model.Color;
import com.codivora.education.chess.model.Position;
import java.util.stream.IntStream;

public final class PieceFactory {
  private PieceFactory() {}

  public static Board standardBoard() {
    Board board = new Board();
    placeBackRank(board, Color.WHITE, 0);
    placePawns(board, Color.WHITE, 1);
    placePawns(board, Color.BLACK, 6);
    placeBackRank(board, Color.BLACK, 7);
    return board;
  }

  public static Piece promoted(Color color) {
    return new Queen(color);
  }

  private static void placeBackRank(Board board, Color color, int row) {
    board.place(new Position(row, 0), new Rook(color));
    board.place(new Position(row, 1), new Knight(color));
    board.place(new Position(row, 2), new Bishop(color));
    board.place(new Position(row, 3), new Queen(color));
    board.place(new Position(row, 4), new King(color));
    board.place(new Position(row, 5), new Bishop(color));
    board.place(new Position(row, 6), new Knight(color));
    board.place(new Position(row, 7), new Rook(color));
  }

  private static void placePawns(Board board, Color color, int row) {
    IntStream.range(0, Board.SIZE)
        .forEach(col -> board.place(new Position(row, col), new Pawn(color)));
  }
}
