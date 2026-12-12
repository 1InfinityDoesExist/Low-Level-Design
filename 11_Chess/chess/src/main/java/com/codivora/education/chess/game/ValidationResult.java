package com.codivora.education.chess.game;

import com.codivora.education.chess.move.Move;

public record ValidationResult(boolean legal, String reason, Move move) {
  public static ValidationResult accept(Move move) {
    return new ValidationResult(true, "legal", move);
  }

  public static ValidationResult reject(String reason) {
    return new ValidationResult(false, reason, null);
  }
}
