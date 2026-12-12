package com.codivora.education.snakeladder.board;

public final class ExactFinishRule implements MoveRule {
  @Override
  public int landingCell(int from, int roll, int size) {
    int tentative = from + roll;
    return tentative > size ? from : tentative;
  }

  @Override
  public String label() {
    return "exact-finish (overshoot stays put)";
  }
}
