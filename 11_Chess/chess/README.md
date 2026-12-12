# Chess (LLD)

Runnable module for the Chess design deep-dive — the polymorphism showcase. It models an
8x8 board, a `Piece` hierarchy, the three-layer move-validation pipeline, and full
check / checkmate / stalemate detection.

## What it demonstrates
- **Polymorphism (Strategy)**: `Piece` is abstract; `King/Queen/Rook/Bishop/Knight/Pawn`
  each override `canMove(from, to, board)`. The board asks the piece — never a
  `switch(type)`.
- **Three-layer validation** (`MoveValidator`): Layer 1 piece rule + capture/turn checks,
  Layer 2 path-clear for sliding pieces, Layer 3 own-king safety by **simulating on a
  board copy** (catches pins). The classic pinned-bishop case is in the demo.
- **Check / checkmate / stalemate**: all reuse `canMove` + simulation. `statusFor` returns
  CHECK vs CHECKMATE vs STALEMATE — the difference is one boolean (are you in check?).
  The demo plays the four-move **Scholar's mate** to CHECKMATE.
- **Special moves**: castling (with the through-check rule), en passant (last-move state),
  and promotion (post-move transformation via `PieceFactory`).
- **Command**: `Move` is a reversible action carrying the captured piece and flags;
  `execute` / `undo` power both real undo and the Layer-3 simulation.
- **State** (`GameStatus` machine, terminal states block further moves), **Factory**
  (`PieceFactory`), **Observer** (`GameObserver` / `ConsoleObserver`), single-threaded
  (no locks, as the chapter stresses).

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes com.codivora.education.chess.ChessDemo
```
