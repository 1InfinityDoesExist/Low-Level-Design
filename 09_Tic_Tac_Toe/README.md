# Tic-Tac-Toe — Spring Boot Examples

Low-level design of Tic-Tac-Toe, demonstrated as a runnable simulation.

## Modules

- `tic-tac-toe` — the full design (board, players, game state machine) built around an **O(1)
  signed-counter win check** on an `n x n` board, with a `main()` demo tracing a diagonal win, a
  draw, invalid-move guards, and the 4x4 OCP extension.

## Build

```
mvn -q -o compile
```

Then run the demo:

```
cd tic-tac-toe
java -cp target/classes com.codivora.education.tictactoe.TicTacToeApplication
```
