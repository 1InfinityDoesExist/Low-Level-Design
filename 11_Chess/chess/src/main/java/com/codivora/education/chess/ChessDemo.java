package com.codivora.education.chess;

import com.codivora.education.chess.board.Board;
import com.codivora.education.chess.board.BoardPrinter;
import com.codivora.education.chess.game.ConsoleObserver;
import com.codivora.education.chess.game.Game;
import com.codivora.education.chess.game.MoveValidator;
import com.codivora.education.chess.game.ValidationResult;
import com.codivora.education.chess.model.Color;
import com.codivora.education.chess.model.Position;
import com.codivora.education.chess.move.MoveHistory;
import com.codivora.education.chess.piece.Bishop;
import com.codivora.education.chess.piece.King;
import com.codivora.education.chess.piece.Knight;
import com.codivora.education.chess.piece.Pawn;
import com.codivora.education.chess.piece.Queen;
import com.codivora.education.chess.piece.Rook;

public final class ChessDemo {
  private ChessDemo() {}

  public static void main(String[] args) {
    polymorphicPieces();
    legalOpening();
    rejectedMoves();
    pinnedPiece();
    Game mate = scholarsMate();
    stalemate();
    castling();
    enPassant();
    promotion();
    undoDemo();
    terminalGuard(mate);
  }

  private static void polymorphicPieces() {
    section("1. Polymorphism: each piece answers canMove with its own geometry (Layer 1)");
    Board board = new Board();
    board.place(Position.of("b1"), new Knight(Color.WHITE));
    board.place(Position.of("c1"), new Bishop(Color.WHITE));
    board.place(Position.of("a1"), new Rook(Color.WHITE));
    board.place(Position.of("d1"), new Queen(Color.WHITE));
    board.place(Position.of("e1"), new King(Color.WHITE));
    board.place(Position.of("e2"), new Pawn(Color.WHITE));
    shape(board, "b1", "c3");
    shape(board, "b1", "b3");
    shape(board, "c1", "h6");
    shape(board, "a1", "a5");
    shape(board, "d1", "h5");
    shape(board, "d1", "e3");
    shape(board, "e1", "f1");
    shape(board, "e2", "e4");
    shape(board, "e2", "f3");
  }

  private static void shape(Board board, String from, String to) {
    Position a = Position.of(from);
    Position b = Position.of(to);
    boolean ok = board.pieceAt(a).canMove(a, b, board);
    print(board.pieceAt(a).name() + " " + from + "->" + to + " : " + ok);
  }

  private static void legalOpening() {
    section("2. Legal opening: composition Game->Board->Piece drives real moves");
    Game game = Game.standard();
    game.addObserver(new ConsoleObserver());
    game.makeMove("e2", "e4");
    game.makeMove("e7", "e5");
    game.makeMove("g1", "f3");
    game.makeMove("b8", "c6");
    System.out.println(BoardPrinter.render(game.board()));
    print("status = " + game.status() + ", to move = " + game.currentColor());
  }

  private static void rejectedMoves() {
    section("3. Rejections: turn, own-capture, blocked path, illegal shape");
    Game game = Game.standard();
    game.addObserver(new ConsoleObserver());
    game.makeMove("e7", "e5");
    game.makeMove("b1", "d2");
    game.makeMove("a1", "a4");
    game.makeMove("b1", "b3");
  }

  private static void pinnedPiece() {
    section("4. Three-layer validation: the pinned bishop (Layer 3 king-safety)");
    MoveValidator validator = new MoveValidator();
    Board pinned = new Board();
    pinned.place(Position.of("e1"), new King(Color.WHITE));
    pinned.place(Position.of("e2"), new Bishop(Color.WHITE));
    pinned.place(Position.of("e8"), new Rook(Color.BLACK));
    ValidationResult pin =
        validator.validate(
            pinned, Position.of("e2"), Position.of("c4"), Color.WHITE, new MoveHistory());
    print(
        "Bishop e2->c4 with a black rook on e8: legal=" + pin.legal() + " (" + pin.reason() + ")");

    Board free = new Board();
    free.place(Position.of("e1"), new King(Color.WHITE));
    free.place(Position.of("e2"), new Bishop(Color.WHITE));
    ValidationResult noPin =
        validator.validate(
            free, Position.of("e2"), Position.of("c4"), Color.WHITE, new MoveHistory());
    print(
        "Bishop e2->c4 with no rook behind it:  legal="
            + noPin.legal()
            + " (same shape, Layer 3 is the decider)");
  }

  private static Game scholarsMate() {
    section("5. Check reuse: the four-move Scholar's mate ends in CHECKMATE");
    Game game = Game.standard();
    game.addObserver(new ConsoleObserver());
    game.makeMove("e2", "e4");
    game.makeMove("e7", "e5");
    game.makeMove("f1", "c4");
    game.makeMove("b8", "c6");
    game.makeMove("d1", "h5");
    game.makeMove("g8", "f6");
    game.makeMove("h5", "f7");
    System.out.println(BoardPrinter.render(game.board()));
    print("final status = " + game.status());
    return game;
  }

  private static void stalemate() {
    section("6. Stalemate vs checkmate: same no-moves, one boolean apart");
    MoveValidator validator = new MoveValidator();
    Board board = new Board();
    board.place(Position.of("a6"), new King(Color.WHITE));
    board.place(Position.of("b6"), new Queen(Color.WHITE));
    board.place(Position.of("a8"), new King(Color.BLACK));
    print("black in check? " + validator.isInCheck(Color.BLACK, board));
    print(
        "black status = "
            + validator.statusFor(Color.BLACK, board, new MoveHistory())
            + " (not in check + no legal move = draw)");
  }

  private static void castling() {
    section("7a. Special move: kingside castling (extra state + a pipeline rule)");
    Board board = new Board();
    board.place(Position.of("e1"), new King(Color.WHITE));
    board.place(Position.of("h1"), new Rook(Color.WHITE));
    board.place(Position.of("e8"), new King(Color.BLACK));
    Game game = new Game(board, Color.WHITE);
    game.addObserver(new ConsoleObserver());
    game.makeMove("e1", "g1");
    System.out.println(BoardPrinter.render(game.board()));
  }

  private static void enPassant() {
    section("7b. Special move: en passant (needs last-move state)");
    Board board = new Board();
    board.place(Position.of("e5"), new Pawn(Color.WHITE));
    board.place(Position.of("e1"), new King(Color.WHITE));
    board.place(Position.of("e8"), new King(Color.BLACK));
    board.place(Position.of("d7"), new Pawn(Color.BLACK));
    Game game = new Game(board, Color.BLACK);
    game.addObserver(new ConsoleObserver());
    game.makeMove("d7", "d5");
    game.makeMove("e5", "d6");
    System.out.println(BoardPrinter.render(game.board()));
    print("the black d5 pawn was captured en passant, white pawn now on d6");
  }

  private static void promotion() {
    section("7c. Special move: promotion (a post-move transformation via factory)");
    Board board = new Board();
    board.place(Position.of("e7"), new Pawn(Color.WHITE));
    board.place(Position.of("a1"), new King(Color.WHITE));
    board.place(Position.of("h6"), new King(Color.BLACK));
    Game game = new Game(board, Color.WHITE);
    game.addObserver(new ConsoleObserver());
    game.makeMove("e7", "e8");
    System.out.println(BoardPrinter.render(game.board()));
  }

  private static void undoDemo() {
    section("8. Command pattern: undo restores the captured piece");
    Board board = new Board();
    board.place(Position.of("a1"), new Rook(Color.WHITE));
    board.place(Position.of("a5"), new Pawn(Color.BLACK));
    board.place(Position.of("e1"), new King(Color.WHITE));
    board.place(Position.of("e8"), new King(Color.BLACK));
    Game game = new Game(board, Color.WHITE);
    game.makeMove("a1", "a5");
    print("after Ra1xa5 (pawn captured):");
    System.out.println(BoardPrinter.render(game.board()));
    game.undo();
    print("after undo (pawn restored, rook back on a1):");
    System.out.println(BoardPrinter.render(game.board()));
  }

  private static void terminalGuard(Game finished) {
    section("9. State machine: a terminal game rejects further moves");
    print("status = " + finished.status());
    try {
      finished.makeMove("a2", "a3");
    } catch (IllegalStateException e) {
      print("move after game over -> " + e.getMessage());
    }
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
