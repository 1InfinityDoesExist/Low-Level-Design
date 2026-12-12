package com.codivora.education.chess.game;

import com.codivora.education.chess.model.GameStatus;
import com.codivora.education.chess.model.Position;
import com.codivora.education.chess.move.Move;

public final class ConsoleObserver implements GameObserver {
  @Override
  public void onMove(Move move, GameStatus status) {
    String suffix = status == GameStatus.ACTIVE ? "" : "  [" + status + "]";
    System.out.println("  played " + move.notation() + suffix);
  }

  @Override
  public void onRejected(Position from, Position to, String reason) {
    System.out.println("  REJECTED " + from + "-" + to + ": " + reason);
  }
}
