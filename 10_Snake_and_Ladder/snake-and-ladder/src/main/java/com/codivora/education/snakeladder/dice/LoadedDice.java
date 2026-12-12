package com.codivora.education.snakeladder.dice;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public final class LoadedDice implements Dice {
  private final Deque<Integer> scripted;

  public LoadedDice(int... sequence) {
    if (sequence.length == 0) {
      throw new IllegalArgumentException("loaded dice needs a scripted sequence");
    }
    this.scripted = new ArrayDeque<>();
    for (int value : sequence) {
      if (value < 1) {
        throw new IllegalArgumentException("dice value must be positive: " + value);
      }
      scripted.addLast(value);
    }
  }

  @Override
  public int roll() {
    Integer next = scripted.pollFirst();
    if (next == null) {
      throw new IllegalStateException("loaded dice sequence is exhausted");
    }
    scripted.addLast(next);
    return next;
  }

  public List<Integer> remaining() {
    return List.copyOf(scripted);
  }

  @Override
  public String label() {
    return "LoadedDice(scripted)";
  }
}
