package com.codivora.education.chess.board;

import com.codivora.education.chess.model.Color;
import com.codivora.education.chess.model.Position;
import com.codivora.education.chess.piece.King;
import com.codivora.education.chess.piece.Piece;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class Board {
  public static final int SIZE = 8;

  private final Piece[][] grid = new Piece[SIZE][SIZE];

  public Piece pieceAt(Position position) {
    return grid[position.row()][position.col()];
  }

  public boolean isEmpty(Position position) {
    return pieceAt(position) == null;
  }

  public void place(Position position, Piece piece) {
    grid[position.row()][position.col()] = piece;
  }

  public void remove(Position position) {
    grid[position.row()][position.col()] = null;
  }

  public boolean isPathClear(Position from, Position to) {
    int dr = Integer.compare(to.row(), from.row());
    int dc = Integer.compare(to.col(), from.col());
    int row = from.row() + dr;
    int col = from.col() + dc;
    while (row != to.row() || col != to.col()) {
      if (grid[row][col] != null) {
        return false;
      }
      row += dr;
      col += dc;
    }
    return true;
  }

  public Position findKing(Color color) {
    return positions()
        .filter(position -> pieceAt(position) instanceof King king && king.color() == color)
        .findFirst()
        .orElseThrow(() -> new IllegalStateException("no " + color + " king on the board"));
  }

  public List<PlacedPiece> piecesOf(Color color) {
    return positions()
        .filter(position -> pieceAt(position) != null && pieceAt(position).color() == color)
        .map(position -> new PlacedPiece(position, pieceAt(position)))
        .collect(Collectors.toCollection(ArrayList::new));
  }

  public static Stream<Position> positions() {
    return IntStream.range(0, SIZE * SIZE)
        .mapToObj(index -> new Position(index / SIZE, index % SIZE));
  }

  public Board copy() {
    Board clone = new Board();
    for (int row = 0; row < SIZE; row++) {
      for (int col = 0; col < SIZE; col++) {
        Piece piece = grid[row][col];
        if (piece != null) {
          clone.grid[row][col] = piece.copy();
        }
      }
    }
    return clone;
  }
}
