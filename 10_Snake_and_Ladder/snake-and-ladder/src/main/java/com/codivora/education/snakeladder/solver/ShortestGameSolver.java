package com.codivora.education.snakeladder.solver;

import com.codivora.education.snakeladder.board.Board;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.OptionalInt;

public final class ShortestGameSolver {
  private static final int FACES = 6;

  private final Board board;

  public ShortestGameSolver(Board board) {
    this.board = Objects.requireNonNull(board, "board");
  }

  public OptionalInt fewestRollsToWin() {
    int size = board.size();
    boolean[] seen = new boolean[size + 1];
    Deque<int[]> frontier = new ArrayDeque<>();
    frontier.add(new int[] {0, 0});
    seen[0] = true;
    while (!frontier.isEmpty()) {
      int[] node = frontier.poll();
      int cell = node[0];
      int rolls = node[1];
      if (cell == size) {
        return OptionalInt.of(rolls);
      }
      for (int face = 1; face <= FACES; face++) {
        int next = cell + face;
        if (next > size) {
          continue;
        }
        int landed = board.landingAfterJumps(next);
        if (!seen[landed]) {
          seen[landed] = true;
          frontier.add(new int[] {landed, rolls + 1});
        }
      }
    }
    return OptionalInt.empty();
  }
}
