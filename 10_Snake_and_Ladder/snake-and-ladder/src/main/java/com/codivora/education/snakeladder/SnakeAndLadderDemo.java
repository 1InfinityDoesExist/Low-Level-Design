package com.codivora.education.snakeladder;

import com.codivora.education.snakeladder.board.Board;
import com.codivora.education.snakeladder.board.BoardFactory;
import com.codivora.education.snakeladder.board.BounceBackRule;
import com.codivora.education.snakeladder.board.ExactFinishRule;
import com.codivora.education.snakeladder.board.MoveOutcome;
import com.codivora.education.snakeladder.dice.Dice;
import com.codivora.education.snakeladder.dice.LoadedDice;
import com.codivora.education.snakeladder.dice.MultipleDice;
import com.codivora.education.snakeladder.dice.StandardDice;
import com.codivora.education.snakeladder.event.ConsoleTraceListener;
import com.codivora.education.snakeladder.game.Game;
import com.codivora.education.snakeladder.game.MoveCommand;
import com.codivora.education.snakeladder.game.Player;
import com.codivora.education.snakeladder.solver.ShortestGameSolver;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class SnakeAndLadderDemo {
  private SnakeAndLadderDemo() {}

  public static void main(String[] args) {
    Game fullGame = fullSeededGame();
    oneMapLookup();
    exactLandingVsBounce();
    extraTurnOnSix();
    chainedJumpsAndCycleGuard();
    diceStrategySwap();
    stateMachineGuard();
    commandLog(fullGame);
    fewestRollsBfs();
  }

  private static Game fullSeededGame() {
    section("1. Full game, seeded dice, turn queue (deterministic trace)");
    Board board = BoardFactory.standard();
    Dice dice = new StandardDice(7L);
    Game game = new Game(board, dice, List.of(new Player("Ann"), new Player("Bob")));
    game.addListener(new ConsoleTraceListener());
    print(
        "board size "
            + board.size()
            + ", "
            + board.jumpCount()
            + " jumps, rule = "
            + board.moveRule().label());
    Player winner = game.play();
    print("winner = " + winner.name() + " (queue rotation handled any player count)");
    return game;
  }

  private static void oneMapLookup() {
    section("2. One jumps map: a ladder and a snake are the SAME O(1) lookup");
    Board board = BoardFactory.standard();
    MoveOutcome ladder = board.resolve(0, 1);
    MoveOutcome snake = board.resolve(11, 5);
    print("from 0 roll 1 -> landed " + ladder.landed() + " -> ladder up to " + ladder.finalCell());
    print("from 11 roll 5 -> landed " + snake.landed() + " -> snake down to " + snake.finalCell());
    print("both went through board.resolve(): jumps.getOrDefault, no if-per-square");
  }

  private static void exactLandingVsBounce() {
    section("3. Exact-landing rule vs bounce-back (movement Strategy)");
    Board exact = new Board(100, Map.of(), new ExactFinishRule(), false);
    Board bounce = new Board(100, Map.of(), new BounceBackRule(), false);
    MoveOutcome overshootExact = exact.resolve(98, 5);
    MoveOutcome overshootBounce = bounce.resolve(98, 5);
    print(
        "at 98 roll 5 (tentative 103) exact  -> "
            + overshootExact.finalCell()
            + " (overshoot stays, never wins)");
    print(
        "at 98 roll 5 (tentative 103) bounce -> "
            + overshootBounce.finalCell()
            + " (reflects off 100)");
    MoveOutcome exactWin = exact.resolve(98, 2);
    print("at 98 roll 2 exact  -> " + exactWin.finalCell() + " (lands exactly on 100 = win)");
  }

  private static void extraTurnOnSix() {
    section("4. Roll-again-on-6 with a three-sixes forfeit guard (Deque turns)");
    Board flat = new Board(100, Map.of(), new ExactFinishRule(), false);
    Dice loaded = new LoadedDice(6, 6, 6, 4);
    Game game = new Game(flat, loaded, List.of(new Player("Ann"), new Player("Bob")));
    game.addListener(new ConsoleTraceListener());
    game.playSingleTurn();
    game.playSingleTurn();
    game.playSingleTurn();
    game.playSingleTurn();
    print("three sixes did NOT grant a fourth turn: control rotated to Bob");
  }

  private static void chainedJumpsAndCycleGuard() {
    section("5. Chained jumps: apply-once vs chain vs cycle guard");
    Map<Integer, Integer> twoStep = Map.of(4, 62, 62, 19);
    Board once = new Board(100, twoStep, new ExactFinishRule(), false);
    Board chain = new Board(100, twoStep, new ExactFinishRule(), true);
    Board cyclic = BoardFactory.cyclic();
    print(
        "apply-once: from 0 roll 4 -> "
            + once.resolve(0, 4).finalCell()
            + " (stops at first jump target 62)");
    print(
        "chained  : from 0 roll 4 -> "
            + chain.resolve(0, 4).finalCell()
            + " (62 is itself a jump-start -> down to 19)");
    print(
        "cyclic 4<->25 chained: from 0 roll 4 -> "
            + cyclic.resolve(0, 4).finalCell()
            + " (visited-set guard breaks the A->B->A loop)");
  }

  private static void diceStrategySwap() {
    section("6. Dice Strategy: swap fair / loaded / multiple behind one interface");
    printRolls(new StandardDice(1L));
    printRolls(new MultipleDice(2, 3L));
    printRolls(new LoadedDice(4, 6, 2));
  }

  private static void printRolls(Dice dice) {
    String rolls =
        IntStream.range(0, 6)
            .mapToObj(i -> String.valueOf(dice.roll()))
            .collect(Collectors.joining(" "));
    print(String.format("%-24s", dice.label()) + " -> " + rolls);
  }

  private static void stateMachineGuard() {
    section("7. State machine: WAITING -> IN_PROGRESS -> FINISHED blocks late moves");
    Board tiny = new Board(6, Map.of(), new ExactFinishRule(), false);
    Dice loaded = new LoadedDice(6);
    Game game = new Game(tiny, loaded, List.of(new Player("Ann"), new Player("Bob")));
    print("before play, state = " + game.state());
    Player winner = game.play();
    print("after play, state = " + game.state() + ", winner = " + winner.name());
    try {
      game.playSingleTurn();
    } catch (IllegalStateException e) {
      print("late playSingleTurn() rejected -> " + e.getMessage());
    }
  }

  private static void commandLog(Game game) {
    section("8. Command pattern: every move recorded for replay / audit");
    List<MoveCommand> log = game.moveLog();
    print("game 1 recorded " + log.size() + " move commands");
    log.subList(0, Math.min(3, log.size()))
        .forEach(
            command ->
                print(
                    "  "
                        + command.player()
                        + ": "
                        + command.from()
                        + " --roll "
                        + command.roll()
                        + "--> "
                        + command.to()));
    MoveCommand last = log.get(log.size() - 1);
    print("  winning move -> " + last.player() + " to " + last.to());
  }

  private static void fewestRollsBfs() {
    section("9. Algorithmic pivot: fewest rolls to win = BFS over the board graph");
    OptionalInt fewest = new ShortestGameSolver(BoardFactory.standard()).fewestRollsToWin();
    print("standard board minimum dice rolls to reach 100 = " + fewest.orElseThrow());
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
