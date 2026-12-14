package com.codivora.education.chess.board;

import com.codivora.education.chess.model.Color;
import com.codivora.education.chess.model.Position;
import com.codivora.education.chess.piece.Piece;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class BoardPrinter {
  private BoardPrinter() {}

  public static String render(Board board) {
    String rows =
        IntStream.iterate(Board.SIZE - 1, row -> row >= 0, row -> row - 1)
            .mapToObj(
                row ->
                    IntStream.range(0, Board.SIZE)
                        .mapToObj(col -> " " + glyph(board.pieceAt(new Position(row, col))))
                        .collect(Collectors.joining("", "    " + (row + 1) + " ", "\n")))
            .collect(Collectors.joining());
    return rows + "      a b c d e f g h";
  }

  private static char glyph(Piece piece) {
    if (piece == null) {
      return '.';
    }
    char letter = piece.letter();
    return piece.color() == Color.WHITE ? letter : Character.toLowerCase(letter);
  }
}
