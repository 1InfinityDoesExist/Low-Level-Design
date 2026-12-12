package com.codivora.education.tictactoe;

import java.util.List;

public final class TicTacToeApplication {
  private static final Player ALICE = new Player("Alice", Symbol.X);
  private static final Player BOB = new Player("Bob", Symbol.O);

  private TicTacToeApplication() {}

  public static void main(String[] args) {
    diagonalWinWithCounterTrace();
    drawGame();
    invalidMoves();
    largerBoardExtension();
  }

  private static void diagonalWinWithCounterTrace() {
    Game game = new Game(3, ALICE, BOB);
    List<Position> moves =
        List.of(
            new Position(0, 0),
            new Position(1, 0),
            new Position(1, 1),
            new Position(2, 0),
            new Position(2, 2));
    playAndTrace("=== A. X wins on the main diagonal (O(1) signed-counter trace) ===", game, moves);
  }

  private static void drawGame() {
    Game game = new Game(3, ALICE, BOB);
    List<Position> moves =
        List.of(
            new Position(0, 0),
            new Position(0, 1),
            new Position(0, 2),
            new Position(1, 1),
            new Position(1, 0),
            new Position(1, 2),
            new Position(2, 1),
            new Position(2, 0),
            new Position(2, 2));
    playAndTrace("\n=== B. Full board, no line -> DRAW ===", game, moves);
  }

  private static void invalidMoves() {
    System.out.println("\n=== C. Invalid-move guards ===");
    Game game = new Game(3, ALICE, BOB);
    game.move(new Position(0, 0));
    try {
      game.move(new Position(0, 0));
    } catch (InvalidMoveException e) {
      System.out.println("rejected (occupied): " + e.getMessage());
    }
    try {
      game.move(new Position(3, 0));
    } catch (InvalidMoveException e) {
      System.out.println("rejected (out of bounds): " + e.getMessage());
    }
  }

  private static void largerBoardExtension() {
    Game game = new Game(4, ALICE, BOB);
    List<Position> moves =
        List.of(
            new Position(0, 0),
            new Position(1, 0),
            new Position(0, 1),
            new Position(1, 1),
            new Position(0, 2),
            new Position(1, 2),
            new Position(0, 3));
    playAndTrace("\n=== D. Same O(1) check on a 4x4 board (OCP extension) ===", game, moves);
  }

  private static void playAndTrace(String label, Game game, List<Position> moves) {
    System.out.println(label);
    int index = 1;
    for (Position position : moves) {
      Player mover = game.currentPlayer();
      GameState state = game.move(position);
      Board board = game.board();
      System.out.println(
          "move "
              + index
              + ": "
              + mover.name()
              + " ("
              + mover.symbol()
              + ") -> "
              + position
              + "  | row="
              + board.rowSum(position.row())
              + " col="
              + board.colSum(position.col())
              + " diag="
              + board.diagonalSum()
              + " anti="
              + board.antiDiagonalSum()
              + "  => "
              + state);
      index++;
    }
    System.out.print(game.board().render());
    System.out.println("result: " + game.state());
  }
}
