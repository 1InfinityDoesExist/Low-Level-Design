package com.codivora.education.chess.board;

import com.codivora.education.chess.model.Color;
import com.codivora.education.chess.model.Position;
import com.codivora.education.chess.piece.Piece;

public final class BoardPrinter {
  private BoardPrinter() {}

  public static String render(Board board) {
    StringBuilder sb = new StringBuilder();
    for (int row = Board.SIZE - 1; row >= 0; row--) {
      sb.append("    ").append(row + 1).append(' ');
      for (int col = 0; col < Board.SIZE; col++) {
        Piece piece = board.pieceAt(new Position(row, col));
        sb.append(' ').append(glyph(piece));
      }
      sb.append('\n');
    }
    sb.append("      a b c d e f g h");
    return sb.toString();
  }

  private static char glyph(Piece piece) {
    if (piece == null) {
      return '.';
    }
    char letter = piece.letter();
    return piece.color() == Color.WHITE ? letter : Character.toLowerCase(letter);
  }
}
