package com.codivora.education.tictactoe;

import java.util.List;

public final class Game {
  private final Board board;
  private final List<Player> players;
  private int currentIndex;
  private GameState state = GameState.IN_PROGRESS;

  public Game(int boardSize, Player first, Player second) {
    if (first.symbol() == second.symbol()) {
      throw new IllegalArgumentException("players must use different symbols");
    }
    this.board = new Board(boardSize);
    this.players = List.of(first, second);
  }

  public Player currentPlayer() {
    return players.get(currentIndex);
  }

  public GameState state() {
    return state;
  }

  public Board board() {
    return board;
  }

  public GameState move(Position position) {
    if (state != GameState.IN_PROGRESS) {
      throw new InvalidMoveException("game is over: " + state);
    }
    Player player = currentPlayer();
    boolean won = board.place(position, player.symbol());
    if (won) {
      state = player.symbol() == Symbol.X ? GameState.X_WON : GameState.O_WON;
    } else if (board.isFull()) {
      state = GameState.DRAW;
    } else {
      currentIndex = (currentIndex + 1) % players.size();
    }
    return state;
  }
}
