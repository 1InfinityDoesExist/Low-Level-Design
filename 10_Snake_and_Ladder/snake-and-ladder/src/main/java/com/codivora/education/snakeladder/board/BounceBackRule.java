package com.codivora.education.snakeladder.board;

public final class BounceBackRule implements MoveRule {
  @Override
  public int landingCell(int from, int roll, int size) {
    int tentative = from + roll;
    if (tentative <= size) {
      return tentative;
    }
    return size - (tentative - size);
  }

  @Override
  public String label() {
    return "bounce-back (overshoot reflects off the last cell)";
  }
}
