# Snake & Ladder (LLD)

Runnable module for the Snake & Ladder design deep-dive. It models the full game and
demonstrates every pattern and edge rule the chapter teaches: the single **jump-map**,
a **Dice Strategy**, a **Deque** turn queue, and the graded edge cases.

## What it demonstrates
- **One jumps Map** (`Board.jumps` = start -> end): a snake (`end < start`) and a ladder
  (`end > start`) are the SAME `getOrDefault` lookup, O(1), no if-per-square.
- **Dice Strategy**: `StandardDice` (seeded, fair), `LoadedDice` (scripted for
  deterministic tests), `MultipleDice` (sum of k dice). `Game` never calls
  `Math.random()` — the dice is injected (DIP).
- **MoveRule Strategy**: `ExactFinishRule` (overshoot stays put, win only on an exact
  landing) vs `BounceBackRule` (reflect off the last cell).
- **Turn management**: `Deque<Player>` — `offerLast` to rotate, `offerFirst` for the
  roll-again-on-6 variant, with a three-sixes forfeit guard.
- **Chained-jump cycle guard**: `Board` supports apply-once (default) or chained jumps
  with a visited-set that breaks an `A -> B -> A` cycle (no infinite loop).
- **Factory** (`BoardFactory`), **State** (`GameState` WAITING -> IN_PROGRESS ->
  FINISHED blocks late moves), **Observer** (`GameEventListener` / `ConsoleTraceListener`),
  **Command** (`MoveCommand` move log for replay/audit).
- **Algorithmic pivot**: `ShortestGameSolver` computes the fewest dice rolls to win as a
  BFS over the board graph.

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes com.codivora.education.snakeladder.SnakeAndLadderDemo
```
