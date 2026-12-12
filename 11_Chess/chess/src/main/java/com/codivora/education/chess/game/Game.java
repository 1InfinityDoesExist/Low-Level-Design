package com.codivora.education.chess.game;

import com.codivora.education.chess.board.Board;
import com.codivora.education.chess.model.Color;
import com.codivora.education.chess.model.GameStatus;
import com.codivora.education.chess.model.Position;
import com.codivora.education.chess.move.Move;
import com.codivora.education.chess.move.MoveHistory;
import com.codivora.education.chess.piece.PieceFactory;
import java.util.ArrayList;
import java.util.List;

public final class Game {
  private final Board board;
  private final MoveValidator validator = new MoveValidator();
  private final MoveHistory history = new MoveHistory();
  private final List<GameObserver> observers = new ArrayList<>();
  private Color currentColor;
  private GameStatus status = GameStatus.ACTIVE;

  public Game(Board board, Color startColor) {
    this.board = board;
    this.currentColor = startColor;
  }

  public static Game standard() {
    return new Game(PieceFactory.standardBoard(), Color.WHITE);
  }

  public void addObserver(GameObserver observer) {
    observers.add(observer);
  }

  public Board board() {
    return board;
  }

  public Color currentColor() {
    return currentColor;
  }

  public GameStatus status() {
    return status;
  }

  public MoveHistory history() {
    return history;
  }

  public MoveResult makeMove(String from, String to) {
    return makeMove(Position.of(from), Position.of(to));
  }

  public MoveResult makeMove(Position from, Position to) {
    if (status.isTerminal()) {
      throw new IllegalStateException("game is over: " + status);
    }
    ValidationResult result = validator.validate(board, from, to, currentColor, history);
    if (!result.legal()) {
      observers.forEach(observer -> observer.onRejected(from, to, result.reason()));
      return new MoveResult(false, result.reason(), status);
    }
    Move move = result.move();
    move.execute(board);
    history.push(move);
    currentColor = currentColor.opponent();
    status = validator.statusFor(currentColor, board, history);
    observers.forEach(observer -> observer.onMove(move, status));
    return new MoveResult(true, move.notation(), status);
  }

  public void undo() {
    if (history.isEmpty()) {
      return;
    }
    Move last = history.pop();
    last.undo(board);
    currentColor = currentColor.opponent();
    status = validator.statusFor(currentColor, board, history);
  }
}
