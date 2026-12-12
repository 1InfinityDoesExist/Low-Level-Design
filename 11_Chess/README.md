# Chess — Spring Boot examples

Aggregator for the Chess LLD chapter.

## Modules
- `chess` — a full chess engine: polymorphic `Piece.canMove`, the three-layer
  move-validation pipeline (rule -> path -> king-safety via board-copy simulation),
  check / checkmate / stalemate, special moves (castling, en passant, promotion), and
  Command-based undo. Runnable trace via `ChessDemo`.

## Build
```
mvn -q -o compile
```
