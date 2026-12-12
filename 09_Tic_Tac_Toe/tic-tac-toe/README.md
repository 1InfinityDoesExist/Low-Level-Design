# Tic-Tac-Toe

A runnable low-level design of Tic-Tac-Toe with an **O(1) win check** on an `n x n` board.

## Design

- **Signed-counter win check** — `Board` keeps `rowSums`, `colSums`, `diagonalSum`, and
  `antiDiagonalSum`. Each `X` adds `+1`, each `O` adds `-1`. After a move at `(r, c)` only the four
  affected sums are checked; a line is won when a sum reaches `+size` (X) or `-size` (O). This is
  O(1) per move instead of scanning the board.
- **State machine** — `GameState` (`IN_PROGRESS`, `X_WON`, `O_WON`, `DRAW`); `Game` rotates turns,
  applies the win/draw transition, and rejects moves once the game is over.
- **Fail-fast validation** — `InvalidMoveException` for off-board or already-taken cells.
- **OCP** — the same check works for any `size >= 3`, so a 4x4 (k = size) board needs no new code.

## Run

```
mvn -q -o compile
java -cp target/classes com.codivora.education.tictactoe.TicTacToeApplication
```

## What the demo shows

- **A** — X wins on the main diagonal, with the signed counters traced each move.
- **B** — a full board with no line resolves to `DRAW`.
- **C** — invalid moves (occupied cell, out of bounds) are rejected.
- **D** — the identical O(1) check on a 4x4 board.
