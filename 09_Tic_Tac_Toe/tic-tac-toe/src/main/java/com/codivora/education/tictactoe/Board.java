package com.codivora.education.tictactoe;

import java.util.Arrays;

public final class Board {
  private final int size;
  private final Symbol[][] cells;
  private final int[] rowSums;
  private final int[] colSums;
  private int diagonalSum;
  private int antiDiagonalSum;
  private int filledCells;

  public Board(int size) {
    if (size < 3) {
      throw new IllegalArgumentException("board size must be at least 3");
    }
    this.size = size;
    this.cells = new Symbol[size][size];
    for (Symbol[] row : cells) {
      Arrays.fill(row, Symbol.EMPTY);
    }
    this.rowSums = new int[size];
    this.colSums = new int[size];
  }

  public boolean place(Position position, Symbol symbol) {
    validate(position);
    int r = position.row();
    int c = position.col();
    cells[r][c] = symbol;
    filledCells++;
    int delta = symbol == Symbol.X ? 1 : -1;
    rowSums[r] += delta;
    colSums[c] += delta;
    if (r == c) {
      diagonalSum += delta;
    }
    if (r + c == size - 1) {
      antiDiagonalSum += delta;
    }
    return isWinningMove(r, c, symbol);
  }

  private boolean isWinningMove(int r, int c, Symbol symbol) {
    int target = symbol == Symbol.X ? size : -size;
    return rowSums[r] == target
        || colSums[c] == target
        || (r == c && diagonalSum == target)
        || (r + c == size - 1 && antiDiagonalSum == target);
  }

  private void validate(Position position) {
    int r = position.row();
    int c = position.col();
    if (r < 0 || r >= size || c < 0 || c >= size) {
      throw new InvalidMoveException(position + " is off the " + size + "x" + size + " board");
    }
    if (cells[r][c] != Symbol.EMPTY) {
      throw new InvalidMoveException("cell " + position + " is already taken by " + cells[r][c]);
    }
  }

  public boolean isFull() {
    return filledCells == size * size;
  }

  public int size() {
    return size;
  }

  public Symbol at(int row, int col) {
    return cells[row][col];
  }

  public int rowSum(int row) {
    return rowSums[row];
  }

  public int colSum(int col) {
    return colSums[col];
  }

  public int diagonalSum() {
    return diagonalSum;
  }

  public int antiDiagonalSum() {
    return antiDiagonalSum;
  }

  public String render() {
    StringBuilder sb = new StringBuilder();
    for (int r = 0; r < size; r++) {
      for (int c = 0; c < size; c++) {
        sb.append(cells[r][c] == Symbol.EMPTY ? "." : cells[r][c].name());
        if (c < size - 1) {
          sb.append(' ');
        }
      }
      sb.append('\n');
    }
    return sb.toString();
  }
}
