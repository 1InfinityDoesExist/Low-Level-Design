package com.codivora.education.snakeladder.dice;

import java.util.Random;

public final class StandardDice implements Dice {
  private final int faces;
  private final Random random;

  public StandardDice(long seed) {
    this(6, seed);
  }

  public StandardDice(int faces, long seed) {
    if (faces < 2) {
      throw new IllegalArgumentException("a die needs at least 2 faces");
    }
    this.faces = faces;
    this.random = new Random(seed);
  }

  @Override
  public int roll() {
    return random.nextInt(faces) + 1;
  }

  @Override
  public String label() {
    return "StandardDice(d" + faces + ", seeded)";
  }
}
