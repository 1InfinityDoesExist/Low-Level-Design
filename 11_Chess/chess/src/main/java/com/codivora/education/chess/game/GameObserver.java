package com.codivora.education.chess.game;

import com.codivora.education.chess.model.GameStatus;
import com.codivora.education.chess.model.Position;
import com.codivora.education.chess.move.Move;

public interface GameObserver {
  void onMove(Move move, GameStatus status);

  void onRejected(Position from, Position to, String reason);
}
