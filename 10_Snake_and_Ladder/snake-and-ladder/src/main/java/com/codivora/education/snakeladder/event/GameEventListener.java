package com.codivora.education.snakeladder.event;

import com.codivora.education.snakeladder.game.TurnResult;

public interface GameEventListener {
  void onTurn(TurnResult result);

  void onWin(String player, int totalTurns);
}
