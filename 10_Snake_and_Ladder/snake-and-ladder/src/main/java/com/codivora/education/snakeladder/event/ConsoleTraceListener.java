package com.codivora.education.snakeladder.event;

import com.codivora.education.snakeladder.board.MoveOutcome;
import com.codivora.education.snakeladder.game.TurnResult;

public final class ConsoleTraceListener implements GameEventListener {
  @Override
  public void onTurn(TurnResult result) {
    MoveOutcome outcome = result.outcome();
    StringBuilder line = new StringBuilder();
    line.append(String.format("%-4s", result.player()))
        .append(" at ")
        .append(String.format("%3d", outcome.from()))
        .append(" rolls ")
        .append(outcome.roll())
        .append(" -> ")
        .append(String.format("%3d", outcome.landed()));
    if (outcome.overshoot()) {
      line.append(" [overshoot: stays put]");
    }
    if (outcome.climbedLadder()) {
      line.append(" [ladder up to ").append(outcome.finalCell()).append("]");
    } else if (outcome.slidDownSnake()) {
      line.append(" [snake down to ").append(outcome.finalCell()).append("]");
    }
    if (result.extraTurn()) {
      line.append(" (rolled a 6: extra turn)");
    }
    if (result.won()) {
      line.append(" *** WINS ***");
    }
    System.out.println("  " + line);
  }

  @Override
  public void onWin(String player, int totalTurns) {
    System.out.println("  " + player + " reached the final cell in " + totalTurns + " turns");
  }
}
