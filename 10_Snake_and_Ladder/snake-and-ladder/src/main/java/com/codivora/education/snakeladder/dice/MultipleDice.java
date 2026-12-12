package com.codivora.education.snakeladder.dice;

import java.util.Random;
import java.util.stream.IntStream;

public final class MultipleDice implements Dice {
  private final int count;
  private final int faces;
  private final Random random;

  public MultipleDice(int count, long seed) {
    this(count, 6, seed);
  }

  public MultipleDice(int count, int faces, long seed) {
    if (count < 1) {
      throw new IllegalArgumentException("need at least one die");
    }
    if (faces < 2) {
      throw new IllegalArgumentException("a die needs at least 2 faces");
    }
    this.count = count;
    this.faces = faces;
    this.random = new Random(seed);
  }

  @Override
  public int roll() {
    return IntStream.range(0, count).map(i -> random.nextInt(faces) + 1).sum();
  }

  @Override
  public String label() {
    return "MultipleDice(" + count + " x d" + faces + ")";
  }
}
