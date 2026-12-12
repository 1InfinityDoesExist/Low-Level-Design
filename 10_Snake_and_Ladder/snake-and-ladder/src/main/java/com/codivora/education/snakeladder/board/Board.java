package com.codivora.education.snakeladder.board;

import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class Board {
  private final int size;
  private final Map<Integer, Integer> jumps;
  private final MoveRule moveRule;
  private final boolean chainJumps;

  public Board(int size, Map<Integer, Integer> jumps, MoveRule moveRule, boolean chainJumps) {
    if (size < 2) {
      throw new IllegalArgumentException("board needs at least 2 cells");
    }
    Objects.requireNonNull(jumps, "jumps");
    this.moveRule = Objects.requireNonNull(moveRule, "moveRule");
    validateJumps(size, jumps);
    this.size = size;
    this.jumps = Map.copyOf(jumps);
    this.chainJumps = chainJumps;
  }

  public int size() {
    return size;
  }

  public MoveRule moveRule() {
    return moveRule;
  }

  public boolean chainsJumps() {
    return chainJumps;
  }

  public int jumpCount() {
    return jumps.size();
  }

  public MoveOutcome resolve(int from, int roll) {
    if (roll < 1) {
      throw new IllegalArgumentException("roll must be positive");
    }
    int tentative = from + roll;
    int landed = moveRule.landingCell(from, roll, size);
    int finalCell = applyJumps(landed);
    return new MoveOutcome(from, roll, tentative, landed, finalCell, tentative > size);
  }

  public int landingAfterJumps(int cell) {
    return applyJumps(cell);
  }

  private int applyJumps(int cell) {
    if (!chainJumps) {
      return jumps.getOrDefault(cell, cell);
    }
    Set<Integer> visited = new HashSet<>();
    int current = cell;
    while (jumps.containsKey(current) && visited.add(current)) {
      current = jumps.get(current);
    }
    return current;
  }

  private static void validateJumps(int size, Map<Integer, Integer> jumps) {
    jumps.forEach(
        (start, end) -> {
          if (start < 1 || start > size || end < 1 || end > size) {
            throw new IllegalArgumentException("jump out of board bounds: " + start + "->" + end);
          }
          if (start.equals(end)) {
            throw new IllegalArgumentException("a jump cannot start and end on the same cell");
          }
          if (start == size) {
            throw new IllegalArgumentException("the final cell cannot be a jump start");
          }
        });
  }
}
