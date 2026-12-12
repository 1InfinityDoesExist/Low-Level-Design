package com.codivora.education.chess.move;

import java.util.ArrayDeque;
import java.util.Deque;

public final class MoveHistory {
  private final Deque<Move> moves = new ArrayDeque<>();

  public void push(Move move) {
    moves.push(move);
  }

  public Move pop() {
    return moves.pop();
  }

  public Move last() {
    return moves.peek();
  }

  public boolean isEmpty() {
    return moves.isEmpty();
  }

  public int size() {
    return moves.size();
  }
}
