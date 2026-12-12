package com.codivora.education.snakeladder.board;

public interface MoveRule {
  int landingCell(int from, int roll, int size);

  String label();
}
