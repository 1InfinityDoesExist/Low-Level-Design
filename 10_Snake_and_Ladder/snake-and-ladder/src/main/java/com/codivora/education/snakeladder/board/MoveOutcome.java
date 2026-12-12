package com.codivora.education.snakeladder.board;

public record MoveOutcome(
    int from, int roll, int tentative, int landed, int finalCell, boolean overshoot) {

  public boolean jumped() {
    return finalCell != landed;
  }

  public boolean climbedLadder() {
    return finalCell > landed;
  }

  public boolean slidDownSnake() {
    return finalCell < landed;
  }
}
