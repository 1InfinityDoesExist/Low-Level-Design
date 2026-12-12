package com.codivora.education.snakeladder.game;

import com.codivora.education.snakeladder.board.Board;
import com.codivora.education.snakeladder.board.MoveOutcome;
import com.codivora.education.snakeladder.dice.Dice;
import com.codivora.education.snakeladder.event.GameEventListener;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class Game {
  private static final int EXTRA_TURN_FACE = 6;
  private static final int MAX_SIXES_IN_A_ROW = 3;

  private final Board board;
  private final Dice dice;
  private final Deque<Player> turnOrder;
  private final List<GameEventListener> listeners = new ArrayList<>();
  private final List<MoveCommand> moveLog = new ArrayList<>();

  private GameState state = GameState.WAITING;
  private Player winner;
  private int turnCount;
  private int sixStreak;

  public Game(Board board, Dice dice, List<Player> players) {
    this.board = Objects.requireNonNull(board, "board");
    this.dice = Objects.requireNonNull(dice, "dice");
    Objects.requireNonNull(players, "players");
    if (players.size() < 2) {
      throw new IllegalArgumentException("a game needs at least 2 players");
    }
    this.turnOrder = new ArrayDeque<>(players);
  }

  public void addListener(GameEventListener listener) {
    listeners.add(Objects.requireNonNull(listener, "listener"));
  }

  public GameState state() {
    return state;
  }

  public Optional<Player> winner() {
    return Optional.ofNullable(winner);
  }

  public List<MoveCommand> moveLog() {
    return List.copyOf(moveLog);
  }

  public int turnCount() {
    return turnCount;
  }

  public Player play() {
    if (state != GameState.WAITING) {
      throw new IllegalStateException("game already started");
    }
    state = GameState.IN_PROGRESS;
    while (winner == null) {
      playSingleTurn();
    }
    return winner;
  }

  public TurnResult playSingleTurn() {
    if (state == GameState.FINISHED) {
      throw new IllegalStateException("game is over; no more turns");
    }
    state = GameState.IN_PROGRESS;
    Player current = turnOrder.pollFirst();
    int roll = dice.roll();
    MoveOutcome outcome = board.resolve(current.position(), roll);
    current.moveTo(outcome.finalCell());
    turnCount++;
    moveLog.add(new MoveCommand(current.name(), outcome.from(), roll, outcome.finalCell()));

    boolean won = current.position() == board.size();
    boolean extraTurn = !won && grantsExtraTurn(roll);
    TurnResult result = new TurnResult(current.name(), outcome, extraTurn, won);
    listeners.forEach(listener -> listener.onTurn(result));

    if (won) {
      winner = current;
      state = GameState.FINISHED;
      turnOrder.offerFirst(current);
      listeners.forEach(listener -> listener.onWin(current.name(), turnCount));
      return result;
    }
    if (extraTurn) {
      turnOrder.offerFirst(current);
    } else {
      sixStreak = 0;
      turnOrder.offerLast(current);
    }
    return result;
  }

  private boolean grantsExtraTurn(int roll) {
    if (roll != EXTRA_TURN_FACE) {
      sixStreak = 0;
      return false;
    }
    sixStreak++;
    return sixStreak < MAX_SIXES_IN_A_ROW;
  }
}
